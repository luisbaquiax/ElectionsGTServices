# 02 · SAGA de empadronamiento

El lugar en la mesa pertenece a `AdminElectoralService` y el padrón a `PadronService`. Empadronarse exige confirmar
los dos, y ya no es posible hacerlo en una transacción. `PadronService` orquesta los pasos y, si algo falla después
de reservar, libera el lugar. La comparación con la coreografía está en el
[ADR 0013](../adr/0013-saga-de-empadronamiento.md).

## Camino exitoso

```mermaid
sequenceDiagram
    autonumber
    actor C as Ciudadano
    participant P as PadronService
    participant DB as bd_padron
    participant R as RENAP
    participant A as AdminElectoralService
    participant Q as RabbitMQ
    participant V as VotingService
    participant N as NotificationService

    C->>P: POST /api/v1/elecciones/{codigo}/empadronamiento
    P->>DB: Tx 1: valida elección y plazo, crea la SAGA INICIADA
    P->>R: existencia, habilitación, edad y municipio
    R-->>P: ciudadano habilitado
    P->>DB: Tx 2: anota que va a reservar
    P->>A: PUT /internal/reservas/{sagaId}
    Note over A: Tx: bloquea la mesa,<br/>ocupa un lugar y<br/>guarda la reserva
    A-->>P: mesa y centro asignados
    P->>DB: Tx 3: padrón + SAGA COMPLETADA + evento en el outbox
    P-->>C: 201 con centro y mesa
    P-)Q: EmpadronamientoConfirmado
    Q-)V: guarda al votante en su copia
    Q-)N: registra y envía el correo
```

Ninguna transacción de la base está abierta mientras se espera a RENAP o a `AdminElectoralService`.

## Camino compensado

El lugar se reservó, pero no se pudo guardar el padrón.

```mermaid
sequenceDiagram
    autonumber
    actor C as Ciudadano
    participant P as PadronService
    participant DB as bd_padron
    participant A as AdminElectoralService

    C->>P: POST /api/v1/elecciones/{codigo}/empadronamiento
    Note over P,A: Valida en RENAP y reserva, igual que en el camino exitoso
    A-->>P: mesa y centro asignados
    P-xDB: Tx 3: falla, se revierte completa
    P->>DB: SAGA COMPENSANDO, con el motivo
    P->>A: DELETE /internal/reservas/{sagaId}
    Note over A: Tx: reserva LIBERADA<br/>y un lugar ocupado menos
    A-->>P: 204
    P->>DB: SAGA COMPENSADA
    P-->>C: error con Problem Details

    opt La liberación no respondió
        loop cada vez más espaciado, hasta confirmarse
            P->>A: DELETE /internal/reservas/{sagaId}
        end
        P->>DB: SAGA COMPENSADA
    end
```

## Reserva sin respuesta

Si la reserva agota su tiempo no se sabe si ocupó un lugar, así que se trata como si lo hubiera ocupado.

```mermaid
sequenceDiagram
    autonumber
    participant P as PadronService
    participant A as AdminElectoralService

    P-xA: PUT /internal/reservas/{sagaId}, tiempo agotado
    P->>P: SAGA COMPENSANDO
    P->>A: DELETE /internal/reservas/{sagaId}
    alt la reserva sí se había guardado
        A->>A: pasa a LIBERADA y resta un lugar
    else la reserva aún no llega
        A->>A: guarda el id como LIBERADA, sin restar
        P--)A: la reserva llega tarde
        A--)P: rechazada, ese id ya se liberó
    end
```

Reservar y liberar son idempotentes por el id de la SAGA: repetirlos no ocupa ni libera dos lugares.

## Estados

```mermaid
stateDiagram-v2
    [*] --> INICIADA
    INICIADA --> COMPLETADA : padrón guardado
    INICIADA --> FALLIDA : falla sin haber reservado
    INICIADA --> COMPENSANDO : falla después de reservar, o reserva incierta
    COMPENSANDO --> COMPENSADA : lugar liberado
    COMPLETADA --> [*]
    FALLIDA --> [*]
    COMPENSADA --> [*]
```

| Situación | SAGA | Respuesta |
|---|---|---|
| Sin cupo, municipio sin centros o plazo vencido | `FALLIDA` | 409 o 422, con el motivo |
| RENAP no responde | `FALLIDA` | 503 o 504 |
| Circuito abierto: la reserva no se envió | `FALLIDA` | 503 |
| Reserva con 5xx, conexión rechazada o tiempo agotado | `COMPENSANDO`, luego `COMPENSADA` | 503 o 504 |
| Falla al guardar el padrón | `COMPENSANDO`, luego `COMPENSADA` | El error original |

Una solicitud que no pasa la primera validación, por ejemplo por estar ya empadronado, no crea una SAGA.

**Consulta.** El ciudadano ve sus solicitudes en `GET /api/v1/elecciones/{codigo}/empadronamiento/solicitudes`. El
administrador ve todas las ejecuciones, con sus pasos y el motivo del fallo, en
`GET /api/v1/elecciones/{codigo}/empadronamiento/ejecuciones`.

## Si `PadronService` se detiene a la mitad

Cada paso queda guardado antes de ejecutarse. Un proceso programado busca cada 2 s las SAGA sin terminar cuyo margen
(30 s) ya venció:

| Dónde se detuvo | Qué hace |
|---|---|
| Antes de reservar | La marca `FALLIDA`: no hay nada que liberar |
| Al reservar o después | La pasa a `COMPENSANDO` y libera el lugar |
| Ya estaba compensando | Repite la liberación, con esperas de 5 s hasta 1 min, sin límite de intentos |

## Capacidad de la mesa

`AdminElectoralService` bloquea la fila de la mesa, aplica la regla en el dominio y suma el lugar. Como última
barrera, la restricción `ck_polling_table_occupied` impide que `occupied` supere `capacity`. Las solicitudes
simultáneas por el último lugar terminan con una reserva y un 409 `sin-cupo`.

## Ventana de consistencia

Entre la reserva y la confirmación hay un lugar ocupado **sin** empadronamiento confirmado.

| Caso | Duración de la ventana |
|---|---|
| Camino exitoso | Lo que tarda la respuesta de la reserva y la Tx 3 |
| Compensación inmediata | Lo mismo, más la llamada para liberar |
| `AdminElectoralService` caído al liberar | Hasta que vuelva y se ejecute el siguiente reintento, cerca de 1 min después como máximo |
| `PadronService` se detuvo tras reservar | Hasta que vuelva, más el margen de 30 s |

**En los reportes:**

- `GET /api/v1/elecciones/{codigo}/ocupacion` lee los lugares ocupados del monolito, así que **incluye** los reservados
  sin confirmar. Durante la ventana puede mostrar más ocupación que empadronados tiene el padrón.
- `GET /api/v1/elecciones/{codigo}/padron` solo muestra empadronamientos confirmados.
- La diferencia es temporal y siempre hacia el lado seguro: un lugar puede verse ocupado de más, nunca libre de más,
  así que la capacidad no se excede.
- Para explicar una diferencia, el administrador consulta las ejecuciones con `?estado=INICIADA` o
  `?estado=COMPENSANDO`.

## Cómo demostrar la compensación

El fallo se provoca solo en el perfil `demo` de `PadronService`, para los CUI de `DEMO_CUI_FALLO`; sin el perfil, esa
propiedad no existe. Se recorre con
[06b-saga-fallos.http](../http/produccion/06b-saga-fallos.http).
