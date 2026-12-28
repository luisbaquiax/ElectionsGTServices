# Manual técnico · ElectionsGT

Evolución del monolito del Proyecto 1 a microservicios: cuentas, administración electoral, empadronamiento,
votación y notificaciones, detrás de un Gateway y con eventos de RabbitMQ.

## Contenido

| Documento | Contenido |
|---|---|
| [01 · Arquitectura](01-arquitectura.md) | Arquitectura del sistema (C4 de contexto y contenedores), servicios, rutas del Gateway y arquitectura interna |
| [02 · SAGA de empadronamiento](02-saga-empadronamiento.md) | Secuencias exitosa y compensada, estados, recuperación y ventana de consistencia |
| [03 · Datos y privacidad](03-datos-y-privacidad.md) | Dueño de cada dato, copias locales y privacidad del voto |
| [04 · Eventos y contratos](04-eventos-y-contratos.md) | Flujo de eventos, entrega y duplicados, OpenAPI y endpoints internos |
| [05 · Seguridad y resiliencia](05-seguridad-y-resiliencia.md) | JWT de usuario y de servicio, tiempos, reintentos y CircuitBreaker |
| [06 · Operación y pruebas](06-operacion-y-pruebas.md) | Health checks, logs, pruebas y evidencia |

Los diagramas están en Mermaid dentro de cada documento, y como imagen en [diagrams](diagrams).

Para levantar el sistema y ejecutar las peticiones: [infra/README.md](../../infra/README.md).

## Dónde está cada elemento que pide la entrega

| Elemento | Ubicación |
|---|---|
| C4 de contexto y de contenedores | [01](01-arquitectura.md) |
| ADR de extracción | [0012](../adr/0012-extraccion-de-servicios.md) |
| ADR de la SAGA | [0013](../adr/0013-saga-de-empadronamiento.md) |
| ADR de comunicación y seguridad | [0016](../adr/0016-comunicacion-y-seguridad-entre-servicios.md) |
| ADR de resiliencia | [0017](../adr/0017-resiliencia.md) |
| ADR del riesgo de perder eventos | [0015](../adr/0015-eventos-y-outbox.md) |
| Secuencia de la SAGA | [02](02-saga-empadronamiento.md) |
| Ventana de consistencia y reportes de ocupación | [02](02-saga-empadronamiento.md#ventana-de-consistencia) |
| Propiedad de los datos y datos de otros servicios | [03](03-datos-y-privacidad.md) y [ADR 0014](../adr/0014-datos-de-otros-servicios.md) |
| Catálogo de eventos | [eventos.md](../events/eventos.md) |
| Contratos OpenAPI y endpoints internos | [04](04-eventos-y-contratos.md#contratos-openapi) |
| Modelo de privacidad del voto | [03](03-datos-y-privacidad.md#privacidad-del-voto) y [ADR 0018](../adr/0018-escrutinio-despues-del-cierre.md) |
| Todas las decisiones | [Índice de ADR](../adr/README.md) |
