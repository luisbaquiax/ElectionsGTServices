# Decisiones de arquitectura (ADR)

La numeración continúa la del Proyecto 1. Cada ADR indica si la decisión está aceptada y qué parte
ya está implementada.

| Estado | Significado |
|---|---|
| Aceptado | Decisión tomada. Puede faltar implementarla. |
| Propuesto | Tiene una recomendación, pero falta confirmarla. |

## Proyecto 2

| ADR | Decisión | Estado | Requisito del enunciado |
|---|---|---|---|
| [0012](0012-extraccion-de-servicios.md) | Qué servicios se extraen y por qué | Aceptado | Secciones 2 y 11: ADR de extracción |
| [0013](0013-saga-de-empadronamiento.md) | SAGA orquestada por `PadronService` | Aceptado | Secciones 3 y 11: ADR de la SAGA |
| [0014](0014-datos-de-otros-servicios.md) | Copias locales alimentadas por eventos | Aceptado | Sección 2, regla 3, y estrategia de datos |
| [0015](0015-eventos-y-outbox.md) | Outbox, consumo idempotente y librería propia | Aceptado | Sección 6: riesgo de perder eventos |
| [0016](0016-comunicacion-y-seguridad-entre-servicios.md) | HTTP con Eureka y JWT de servicio | Aceptado | Secciones 7, 9 y 11: ADR de comunicación y seguridad |
| [0017](0017-resiliencia.md) | Tiempos, reintentos, CircuitBreaker y fallback | Aceptado | Secciones 7 y 11: ADR de resiliencia |
| [0018](0018-escrutinio-despues-del-cierre.md) | Escrutinio al recibir `EleccionCerrada` | Aceptado | Sección 4 y privacidad del voto |
| [0019](0019-integraciones-externas.md) | Dónde vive cada integración externa | Propuesto | «Arquitectura objetivo»: ubicación de integraciones |

## Proyecto 1

Se copian sin cambios en [proyecto1](proyecto1). La tabla indica qué sigue vigente.

| ADR | Situación en el Proyecto 2 |
|---|---|
| [0001](proyecto1/0001-monolito-modular-ddd.md) Monolito modular | Vigente dentro de `AdminElectoralService`. Los servicios los define el 0012. |
| [0002](proyecto1/0002-idempotencia.md) Idempotencia | Vigente para el voto y los códigos únicos. No se migró `idempotency_key`, que ninguna clase usaba. |
| [0003](proyecto1/0003-preparacion-microservicios.md) Preparación para microservicios | Reemplazado por el 0012. |
| [0004](proyecto1/0004-renap-sin-replica-local.md) RENAP sin réplica local | Vigente en cada servicio que consulta RENAP. Lo amplía el 0019. |
| [0005](proyecto1/0005-almacenamiento-de-archivos.md) Archivos | Vigente en `AdminElectoralService`. |
| [0006](proyecto1/0006-asignacion-de-mesas.md) Asignación de mesas | Vigente el criterio. La transacción única la reemplaza el 0013. |
| [0007](proyecto1/0007-correo-electronico.md) Correo | Vigente SMTP; el servidor de la entrega pasa a ser Mailpit (0019). El registro y los reintentos cambian con los eventos (0015 y 0017). |
| [0008](proyecto1/0008-privacidad-y-consistencia-del-voto.md) Privacidad del voto | Vigente. El 0018 cambia cuándo ocurre el escrutinio. |
| [0009](proyecto1/0009-pdf-de-resultados.md) PDF, [0010](proyecto1/0010-sql-directo-en-voting.md) SQL directo | Vigentes en `VotingService`. |
| [0011](proyecto1/0011-vertical-slice-architecture.md) Vertical Slice Architecture | Vigente en todos los servicios. |

## Al agregar o cambiar un ADR

1. Usar el siguiente número y las secciones Estado, Contexto, Alternativas, Decisión y Consecuencias.
2. Citar la sección del enunciado que lo motiva.
3. Actualizar este índice. Si una decisión cambia, escribir otro ADR que la reemplace.
