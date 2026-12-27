# ADR 0017: Resiliencia en las llamadas entre servicios

## Estado

Propuesto. Los tiempos máximos de `PadronService` y `NotificationService` ya se pueden configurar. Faltan los
reintentos, el CircuitBreaker y el fallback. Los valores se confirmarán con pruebas.

## Contexto

Toda llamada HTTP a otro servicio necesita un tiempo máximo y reintentos coherentes con el error. Además, se
exige un CircuitBreaker en al menos una llamada y otro patrón en otra (sección 7). Solo hay dos relaciones
HTTP entre servicios (ADR 0016).

## Decisión propuesta

| Llamada | Patrón | Motivo |
|---|---|---|
| Reservar lugar (`PadronService` → `AdminElectoralService`) | CircuitBreaker | Hay un ciudadano esperando: con el monolito caído conviene responder 503 de inmediato |
| Obtener el correo (`NotificationService` → `Users`) | Fallback | Nadie espera la respuesta: la notificación sigue `PENDIENTE` y se reintenta después |
| Liberar lugar (`PadronService` → `AdminElectoralService`) | Reintentos programados | Debe completarse aunque el circuito esté abierto |

Valores iniciales, todos configurables:

| Parámetro | Valor |
|---|---|
| Tiempo de conexión | 2 s |
| Tiempo de respuesta | 5 s |
| Intentos por llamada | 3, con espera creciente |
| Apertura del circuito | 50 % de fallos en 10 llamadas, con un mínimo de 5 |
| Espera con el circuito abierto | 10 s, y luego 3 llamadas de prueba |

- **Se reintenta:** 503, tiempo agotado y conexión rechazada.
- **No se reintenta:** 400, 401, 403, 404 ni 409. Tampoco cuentan como fallo del circuito: el servicio respondió.
- **Escrituras:** reservar y liberar se pueden reintentar porque son idempotentes por el id de la SAGA.
- **Presupuesto total:** la solicitud completa tiene un máximo propio, para que los reintentos no sumen una
  espera mayor que la del cliente o el Gateway.
- **El Gateway no reintenta:** podría repetir escrituras que no son idempotentes, como un voto.

| Situación | Respuesta |
|---|---|
| Conexión rechazada, 503 o circuito abierto | 503 |
| Tiempo agotado | 504, y la SAGA libera el lugar |

## Alternativas descartadas

- **Fallback en la reserva:** no hay un valor sustituto correcto; asignar una mesa sin confirmar podría exceder
  su capacidad.
- **Solo reintentos, sin circuito:** con el monolito caído, cada solicitud esperaría todos los intentos.

## Consecuencias

- Si algún intento de reserva se envió y no respondió, la SAGA compensa aunque el último error sea otro.
- Se demuestra deteniendo `AdminElectoralService`: el circuito se abre, las solicitudes responden 503 sin
  esperar y se recupera al iniciarlo de nuevo.
