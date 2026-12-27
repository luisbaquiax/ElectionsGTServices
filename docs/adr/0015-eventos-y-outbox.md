# ADR 0015: Eventos de negocio con Outbox

## Estado

Aceptado el 27 de diciembre de 2026.
Implementado: la librería `EventsElectionsGt` v1.0.0, `CuentaRegistrada` de `Users`, los seis eventos y
el consumidor de `AdminElectoralService`, y los cinco consumidores de `NotificationService`.

## Contexto

Los eventos se publican después de confirmar la transacción que los origina (sección 6). Si el servicio
falla entre la confirmación y la publicación, el evento se pierde. Perder `EmpadronamientoConfirmado`
impediría votar a un ciudadano, y perder `EleccionCerrada` dejaría la elección sin escrutinio. El enunciado no
exige Outbox, pero sí documentar el riesgo y su mitigación. La entrega es «al menos una vez», así que los
consumidores deben tolerar repeticiones.

## Alternativas

| Alternativa | A favor | En contra |
|---|---|---|
| Publicar después de confirmar | Lo más simple | Pierde el evento si el proceso cae en ese momento |
| Publicar dentro de la transacción | Sin tabla adicional | Puede anunciar algo que luego se revierte |
| **Outbox en la base del servicio** | El cambio y el evento se confirman juntos | Una tabla y un publicador más; pequeña demora |
| Captura de cambios (Debezium) | Sin publicador propio | Otra infraestructura por operar |

## Decisión

- **Publicar:** el caso de uso guarda el evento en `outbox_event`, en la misma transacción que el cambio. Un
  publicador lo envía después y lo marca cuando RabbitMQ confirma que una cola lo recibió.
- **Consumir:** se inserta el id del evento en `processed_event` en la misma transacción que su efecto. Un
  evento repetido no hace nada.
- **Fallos:** el consumidor reintenta con espera creciente. Si no lo logra, el mensaje va a una cola de fallidos.
- **Librería:** `EventsElectionsGt` contiene solo la parte técnica y se distribuye con JitPack. Adapta la que el
  estudiante hizo para TransportesGT.
- **Contratos en cada servicio:** el productor y el consumidor declaran su propio record. El consumidor solo
  incluye los campos que usa.
- **SQL directo en la librería:** usa `JdbcClient` porque necesita `FOR UPDATE SKIP LOCKED` y
  `ON CONFLICT DO NOTHING`, y no obliga a `VotingService` a incluir JPA. Participa en la misma transacción que JPA.

### Dónde se declaran los eventos

| Opción | A favor | En contra |
|---|---|---|
| Records en la librería | El compilador detecta diferencias | Cada cambio exige publicar otra versión y actualizar los servicios |
| **Records en cada servicio** | Los servicios solo comparten el JSON y se despliegan por separado | Campos repetidos; una diferencia no se detecta al compilar |

La diferencia se controla con el catálogo de eventos y una prueba de contrato por evento.

## Consecuencias

- **Riesgo restante:** un evento no se pierde, pero puede retrasarse o repetirse.
- **Orden:** se conserva entre los eventos de un mismo productor mientras no haya reintentos ni varias
  instancias. No hay orden entre productores distintos.
- **Bloqueo:** si un evento no se puede publicar, los siguientes del mismo servicio esperan.
- **Primer arranque:** para dar un evento por publicado basta que exista la cola de un consumidor. Todos deben
  arrancar una vez antes de generar eventos, o los que falten no lo recibirán.
- **Privacidad:** emitir un voto no publica eventos ni escribe en el outbox (ADR 0018).
