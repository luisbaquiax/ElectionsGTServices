# ADR 0013: SAGA orquestada para el empadronamiento

## Estado

Aceptado el 27 de diciembre de 2026. Reemplaza la transacción única del ADR 0006; el criterio para elegir
la mesa no cambia.
Implementado: reservar y liberar en `AdminElectoralService`. Falta la SAGA en `PadronService`.

La respuesta síncrona al cliente está **propuesta** y falta confirmarla.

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
| `VALIDAR_SOLICITUD` | Comprueba la elección, el plazo y que no exista otro empadronamiento | — |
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
- **Respuesta (propuesta):** síncrona, con un tiempo máximo configurable. Conserva el contrato del Proyecto 1.
  Si se agota el tiempo responde 504 y el ciudadano puede consultar el resultado. La alternativa es
  `202 Accepted`, que evita la espera pero obliga al cliente a preguntar por el estado.
- **Demostración:** una propiedad que solo existe en el perfil `demo` hace fallar el registro del padrón
  después de la reserva, para una lista de CUI configurados.

## Consecuencias

- **Ventana visible:** entre la reserva y la confirmación, el reporte de ocupación cuenta un lugar que
  todavía no tiene empadronamiento. Se documenta en el manual técnico.
- **Dependencia:** si el monolito no responde, no hay empadronamientos nuevos. Los ya confirmados no se afectan.
- **Fin del plazo:** una SAGA iniciada a tiempo puede confirmarse poco después del límite. El monolito vuelve
  a comprobar la elección al reservar.
- **Pruebas exigidas:** compensación, liberación repetida, reserva tardía y último lugar con solicitudes
  simultáneas.
