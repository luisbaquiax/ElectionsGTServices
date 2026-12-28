# 04 · Eventos y contratos

El nombre, versión, productor, consumidores, campos y ejemplo de cada evento están en el
[catálogo de eventos](../events/eventos.md). Aquí se explica cómo viajan.

## Quién publica y quién consume

```mermaid
flowchart LR
    U["Users"]:::servicio
    A["AdminElectoral"]:::servicio
    P["Padron"]:::servicio
    V["Voting"]:::servicio
    N["Notification"]:::servicio

    U -->|CuentaRegistrada| N
    A -->|"PartidoEnviado<br/>CandidaturaEnviada<br/>RevisionResuelta"| N
    A -->|EleccionProgramada| P
    A -->|"EleccionProgramada<br/>EleccionAbierta<br/>EleccionCerrada"| V
    P -->|EmpadronamientoConfirmado| V
    P -->|EmpadronamientoConfirmado| N
    V -->|ResultadosDefinitivosPublicados| A

    classDef servicio fill:#1168bd,color:#fff,stroke:#0b4884
```

Todos pasan por el exchange `electionsgt.eventos`. Cada consumidor tiene una cola por productor, por ejemplo
`voting.padron.q`, y cada cola su cola de fallidos, `voting.padron.q.dlq`.

## Entrega

```mermaid
sequenceDiagram
    autonumber
    participant UC as Caso de uso
    participant DB as Base del productor
    participant PB as Publicador
    participant Q as RabbitMQ
    participant C as Consumidor
    participant DC as Base del consumidor

    UC->>DB: Tx: cambio de negocio + outbox_event
    PB->>DB: lee los pendientes, en orden
    PB->>Q: publica
    Q-->>PB: confirma
    PB->>DB: marca como publicado
    Q->>C: entrega
    C->>DC: Tx: processed_event + efecto
    alt idEvento repetido
        C->>C: lo registra en el log y no hace nada
    else falla
        C->>C: 4 reintentos: 1, 2, 4 y 8 s
        C->>Q: si sigue fallando, a la cola .dlq
    end
```

- **No se pierden eventos:** el evento se guarda en la misma transacción que el cambio. Si RabbitMQ está caído, espera
  en el outbox.
- **Entrega al menos una vez:** un evento puede llegar repetido. `processed_event` y el efecto se guardan en la misma
  transacción, así que el segundo no hace nada.
- **Un evento sin cola que lo reciba** queda pendiente y detiene los siguientes de ese servicio.
- **Traza:** el `traceId` de la petición original viaja en el evento y aparece en los logs del consumidor.

La mecánica está en la librería `EventsElectionsGt`. Cada servicio declara sus propios records, y el consumidor solo
los campos que usa. La decisión está en el [ADR 0015](../adr/0015-eventos-y-outbox.md).

## Contratos OpenAPI

| Servicio | Contrato |
|---|---|
| `Users` | [users.json](../openapi/users.json) |
| `AdminElectoralService` | [adminelectoral.json](../openapi/adminelectoral.json) |
| `PadronService` | [padron.json](../openapi/padron.json) |
| `VotingService` | [voting.json](../openapi/voting.json) |
| `NotificationService` | [notifications.json](../openapi/notifications.json) |

### Endpoints internos

Van bajo `/internal/**`, no tienen ruta en el Gateway y solo aceptan la credencial del servicio indicado.

| Servicio | Endpoint | Lo llama | Para qué |
|---|---|---|---|
| `AdminElectoralService` | `PUT /internal/reservas/{sagaId}` | `padron-service` | Reservar un lugar en una mesa |
| `AdminElectoralService` | `DELETE /internal/reservas/{sagaId}` | `padron-service` | Liberarlo |
| `Users` | `POST /internal/cuentas/contacto` | `notification-service` | Obtener el correo de una cuenta. Es `POST` para que el CUI no quede en la URL |

### Errores

Todos los servicios responden Problem Details (`application/problem+json`), con un código estable:

| Estado | Cuándo |
|---|---|
| 400 | Datos con formato inválido |
| 401 / 403 | Sin credencial válida / sin permiso |
| 404 | No existe |
| 409 | Conflicto con el estado actual, por ejemplo `ya-voto` o `sin-cupo` |
| 422 | Regla de negocio incumplida |
| 503 / 504 | Una dependencia no está disponible / no respondió a tiempo |
