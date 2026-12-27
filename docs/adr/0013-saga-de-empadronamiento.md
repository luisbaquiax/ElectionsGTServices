# ADR 0013: SAGA orquestada para el empadronamiento

## Estado

Aceptado el 27 de diciembre de 2026. Reemplaza la transacción única del ADR 0006; el criterio para elegir
la mesa no cambia.
Implementado y probado en `PadronService` (la SAGA) y en `AdminElectoralService` (reservar y liberar).

## Contexto

El lugar en la mesa pertenece al monolito y el padrón a `PadronService`. Si no se completan ambos, ninguno
debe quedar vigente (sección 3), y ya no es posible confirmarlos en una transacción local. La reserva puede
no responder a tiempo: en ese caso no se sabe si el lugar quedó ocupado.

## Alternativas

| Criterio | Orquestación | Coreografía |
|---|---|---|
| Quién decide el siguiente paso | `PadronService` | Cada servicio, al recibir un evento |
| Estado de la ejecución | En una tabla, fácil de consultar | Repartido; hay que reconstruirlo |
| Eventos | Solo el de confirmación | Uno por paso y por compensación |
| Respuesta al ciudadano | Puede ser inmediata | Solo asíncrona |
| Acoplamiento | El orquestador conoce la reserva | Menor entre servicios, pero el flujo queda implícito |

## Decisión

`PadronService` orquesta la SAGA.

| Paso | Qué hace | Compensación |
|---|---|---|
| `VALIDAR_SOLICITUD` | Comprueba la elección, el plazo y que no exista otro empadronamiento. Si falla, la SAGA no llega a crearse | — |
| `VALIDAR_RENAP` | Comprueba existencia, habilitación, edad y municipio | — |
| `RESERVAR_LUGAR` | Pide al monolito un lugar en el municipio de residencia | `LIBERAR_LUGAR` |
| `REGISTRAR_PADRON` y `CONFIRMAR` | En una transacción local: padrón, SAGA `COMPLETADA` y evento `EmpadronamientoConfirmado` en el outbox | — |

```text
INICIADA ──> COMPLETADA
   │
   ├── falla antes de reservar ───────────> FALLIDA
   │
   └── falla después, o reserva incierta ──> COMPENSANDO ──> COMPENSADA
```

- **Estado:** `registration_saga` y `registration_saga_step` guardan el estado, los pasos y el motivo del
  fallo. El ciudadano consulta su solicitud y el administrador, todas.
- **Idempotencia:** el id de la SAGA identifica la reserva. Reservar o liberar dos veces con el mismo id
  tiene un solo efecto.
- **Reserva incierta:** si no hubo respuesta, se libera. Si la liberación llega antes que la reserva, el
  monolito guarda el id como `LIBERADA` y rechaza la reserva tardía.
- **Recuperación:** un proceso programado retoma las SAGA `INICIADA` o `COMPENSANDO` que quedaron
  interrumpidas. La compensación se reintenta hasta confirmarse.
- **Capacidad:** la fila de la mesa se bloquea antes de aplicar la regla del dominio, y la restricción de la
  base impide excederla. Un lugar reservado cuenta como ocupado.
- **Respuesta:** síncrona. El ciudadano recibe su mesa en la misma respuesta y se conserva el contrato del
  Proyecto 1. Si la reserva no responde recibe 503 o 504, y en `GET …/empadronamiento/solicitudes` consulta
  en qué terminó. La alternativa era `202 Accepted`, que evita la espera pero obliga a preguntar por el estado.
- **Demostración:** una propiedad que solo existe en el perfil `demo` hace fallar el registro del padrón
  después de la reserva, para una lista de CUI configurados.

### Transacciones

`EmpadronarUseCase` no tiene `@Transactional`, porque llama a RENAP y al monolito (ADR 0004). Cada escritura es
una transacción corta de `EmpadronarTransaccion`, un bean aparte:

```text
Tx 1  crear la SAGA INICIADA            (un índice único impide dos en curso)
      consultar RENAP
Tx 2  guardar que se va a reservar      (si el proceso cae, se sabe que hay que liberar)
      reservar en AdminElectoralService
Tx 3  padrón + SAGA COMPLETADA + EmpadronamientoConfirmado en el outbox
```

El `catch` de cada paso decide si la SAGA falla o se compensa, y relanza la misma excepción:

| Respuesta de la reserva | SAGA | Ciudadano |
|---|---|---|
| Rechazo definitivo: sin cupo, municipio sin centros, plazo | `FALLIDA` | 409 o 422 con ese motivo |
| 5xx, tiempo agotado, conexión rechazada o servicio ausente en Eureka | `COMPENSANDO` | 503 o 504 |
| Circuito abierto: no se envió | `FALLIDA` | 503 |

- Se intenta liberar una vez dentro de la solicitud. Si falla, lo repite el proceso programado, sin límite de
  intentos y con esperas crecientes.
- Cada transacción bloquea la fila de la SAGA y la lee de nuevo. Una solicitud que tardó más que el margen no
  puede completar una SAGA que ya se compensó.
- Si se perdió la respuesta de la base al confirmar la Tx 3, la SAGA ya aparece `COMPLETADA` y no se libera.

## Consecuencias

- **Ventana visible:** entre la reserva y la confirmación, el reporte de ocupación cuenta un lugar que
  todavía no tiene empadronamiento. Se documenta en el manual técnico.
- **Dependencia:** si el monolito no responde, no hay empadronamientos nuevos. Los ya confirmados no se afectan.
- **Fin del plazo:** una SAGA iniciada a tiempo puede confirmarse poco después del límite. El monolito vuelve
  a comprobar la elección al reservar.
- **Pruebas exigidas:** compensación, liberación repetida, reserva tardía y último lugar con solicitudes
  simultáneas.
