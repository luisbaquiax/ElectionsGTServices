# 01 · Arquitectura

## C4 · Nivel 1: contexto

```mermaid
flowchart TB
    publico["<b>Público</b><br/>Consulta sin cuenta"]:::persona
    ciudadano["<b>Ciudadano</b><br/>Se empadrona y vota.<br/>Puede inscribir un partido<br/>y ser su representante"]:::persona
    revisor["<b>Revisor electoral</b><br/>Resuelve las solicitudes"]:::persona
    admin["<b>Administrador electoral</b><br/>Configura la elección<br/>y publica los resultados"]:::persona

    sistema["<b>ElectionsGT</b><br/>Inscripción, empadronamiento,<br/>votación y resultados"]:::sistema

    renap["<b>RENAP simulado</b><br/>Identidad, habilitación<br/>y territorios"]:::externo
    correo["<b>Servidor SMTP</b><br/>Mailpit"]:::externo
    minio["<b>MinIO</b><br/>Logotipos, fotografías<br/>y documentos"]:::externo

    publico -->|HTTP| sistema
    ciudadano -->|HTTP| sistema
    revisor -->|HTTP| sistema
    admin -->|HTTP| sistema
    sistema -->|"HTTPS, OAuth 2.0"| renap
    sistema -->|SMTP| correo
    sistema -->|API S3| minio

    classDef persona fill:#08427b,color:#fff,stroke:#052e56
    classDef sistema fill:#1168bd,color:#fff,stroke:#0b4884
    classDef externo fill:#6b6b6b,color:#fff,stroke:#4a4a4a
```

El representante no es un rol: se deriva de haber inscrito un partido. El administrador y los revisores se crean
al arrancar, desde la configuración.

## Arquitectura del sistema (C4 · Nivel 2: contenedores)

```mermaid
flowchart TB
    cliente["<b>Cliente</b><br/>.http, Postman o navegador"]:::persona
    gateway["<b>Gateway</b> :8080<br/>Único punto de entrada.<br/>Rutas, JWT y CORS"]:::infra
    eureka["<b>EurekaService</b> :8081<br/>Descubrimiento"]:::infra

    subgraph servicios["Servicios"]
        users["<b>Users</b> :8082<br/>Cuentas, login<br/>y emisión del JWT"]:::servicio
        admin["<b>AdminElectoralService</b> :8083<br/>El monolito: elecciones, mesas,<br/>partidos, candidaturas y archivos"]:::servicio
        padron["<b>PadronService</b> :8084<br/>Padrón y SAGA"]:::servicio
        voting["<b>VotingService</b> :8085<br/>Voto, escrutinio<br/>y resultados"]:::servicio
        notif["<b>NotificationService</b> :8086<br/>Correos y reintentos"]:::servicio
    end

    subgraph postgres["PostgreSQL: una base y un usuario por servicio"]
        dbu[("bd_users")]:::datos
        dba[("bd_adminelectoral")]:::datos
        dbp[("bd_padron")]:::datos
        dbv[("bd_voting")]:::datos
        dbn[("bd_notifications")]:::datos
    end

    rabbit{{"<b>RabbitMQ</b><br/>exchange electionsgt.eventos"}}:::datos
    minio[("MinIO")]:::externo
    renap["RENAP simulado"]:::externo
    smtp["Mailpit, SMTP"]:::externo

    cliente -->|HTTP| gateway
    gateway -->|"HTTP, por nombre lógico"| servicios
    gateway -->|consulta| eureka
    servicios -->|se registran| eureka

    padron -->|"HTTP: reservar y liberar"| admin
    notif -->|"HTTP: correo de la cuenta"| users

    users --> dbu
    admin --> dba
    padron --> dbp
    voting --> dbv
    notif --> dbn

    servicios -.->|"publican y consumen eventos"| rabbit

    admin --> minio
    users --> renap
    admin --> renap
    padron --> renap
    notif --> smtp

    classDef persona fill:#08427b,color:#fff,stroke:#052e56
    classDef infra fill:#2d6a4f,color:#fff,stroke:#1b4332
    classDef servicio fill:#1168bd,color:#fff,stroke:#0b4884
    classDef datos fill:#8a4b08,color:#fff,stroke:#5c3205
    classDef externo fill:#6b6b6b,color:#fff,stroke:#4a4a4a
```

Línea continua: llamada directa. Línea punteada: eventos; quién publica y quién consume cada uno está en
[04](04-eventos-y-contratos.md). Las rutas y llamadas internas usan el nombre registrado en Eureka, por ejemplo
`lb://padron-service`, nunca un host y puerto.

## Servicios

| Servicio | Nombre en Eureka | Responsabilidad | Por qué está separado |
|---|---|---|---|
| `Users` | `users-service` | Cuentas, registro, login y JWT | Aísla las credenciales; el login no depende del monolito |
| `AdminElectoralService` | `admin-electoral-service` | El monolito: elecciones, centros, mesas y su ocupación, partidos, candidaturas y archivos | Conserva los módulos restantes |
| `PadronService` | `padron-service` | Padrón y SAGA de empadronamiento | Su carga se concentra antes de la jornada |
| `VotingService` | `voting-service` | Papeleta, voto, participación, escrutinio y resultados | Su carga se concentra en la jornada; aísla el voto |
| `NotificationService` | `notification-service` | Correos, reintentos y su registro | Depende de un proveedor externo que puede fallar |

Las alternativas descartadas, y por qué `Users` emite los tokens en vez del monolito, están en el
[ADR 0012](../adr/0012-extraccion-de-servicios.md).

### Qué pasa si uno se cae

| Caído | Deja de funcionar | Sigue funcionando |
|---|---|---|
| `Users` | Registro y login; los correos que necesitan la dirección esperan | Todo lo demás, para quien ya tiene un token |
| `AdminElectoralService` | Administración y empadronamientos nuevos (503) | Login, voto y consulta de resultados publicados |
| `PadronService` | Empadronarse y consultar el padrón | Votar: `VotingService` tiene su copia |
| `VotingService` | Votar y consultar resultados | Todo lo demás; los eventos esperan en su cola |
| `NotificationService` | Los correos | Todos los trámites; los eventos esperan en su cola |
| RabbitMQ | La entrega de eventos | Los trámites se confirman; el evento espera en el outbox |

## Rutas del Gateway

Se evalúan en este orden. Las dos rutas de `/api/v1/elecciones/**` más específicas van antes que la del monolito.

| Destino | Rutas |
|---|---|
| `users-service` | `/api/v1/auth/**` |
| `padron-service` | `/api/v1/elecciones/{codigo}/empadronamiento/**`, `/api/v1/elecciones/{codigo}/padron/**` |
| `voting-service` | `/api/v1/elecciones/{codigo}/papeleta`, `/votos`, `/participacion` y `/resultados/**` |
| `notification-service` | `/api/v1/notificaciones/**` |
| `admin-electoral-service` | `/api/v1/elecciones/**`, `/api/v1/partidos/**`, `/api/v1/candidaturas/**`, `/api/v1/solicitudes/**`, `/api/v1/archivos/**`, `/api/v1/departamentos/**` |

`/internal/**` no tiene ruta: desde el Gateway responde 404. Con `RELOJ_CONFIGURABLE=true` existen además
`/api/v1/clock`, `/api/v1/clock/padron` y `/api/v1/clock/voting`, que simulan la fecha en pruebas.

## Organización del código

Cada servicio aplica Clean Architecture, Vertical Slice Architecture y REPR. El dominio no depende de Spring Web ni
de JPA. Hay una carpeta por operación, con todo lo que esa operación usa:

```text
modules/padron
├── domain            modelos, políticas y excepciones, sin infraestructura
├── application       puertos de salida y API pública del módulo
├── infrastructure    persistencia, HTTP, eventos y procesos programados
└── usecases
    └── empadronar
        ├── application   Command, UseCase, Transaccion y Result
        └── http          Endpoint, Request o Response y HttpMapper
```

- `AdminElectoralService` sigue siendo modular: sus módulos solo se comunican por su API pública.
- `VotingService` usa SQL directo, sin JPA ([ADR 0010](../adr/proyecto1/0010-sql-directo-en-voting.md)).
- No hay librería de negocio compartida. `EventsElectionsGt`, publicada en JitPack, contiene solo la mecánica de
  los eventos.

### Arquitectura interna de un servicio

Ejemplo real: empadronarse, en `PadronService`. Las flechas indican quién usa o conoce a quién.

```mermaid
flowchart TB
    subgraph slice["usecases/empadronar: todo lo de esta operación"]
        endpoint["<b>http</b><br/>EmpadronarEndpoint<br/>HttpMapper y Response"]:::http
        usecase["<b>application</b><br/>EmpadronarUseCase<br/>Orquesta, sin transacción"]:::app
        tx["<b>application</b><br/>EmpadronarTransaccion<br/>Escribe, con @Transactional"]:::app
    end

    dominio["<b>domain</b><br/>EjecucionSaga, Empadronamiento<br/>reglas y excepciones"]:::dominio
    puertos["<b>application/port/out</b><br/>IReservaMesa, ISagaRepository<br/>IPadronRepository, IEleccionRepository"]:::puerto

    subgraph infra["infrastructure"]
        http["<b>http</b><br/>AdminElectoralReservaAdapter"]:::infra
        jpa["<b>persistence</b><br/>SagaPersistenceAdapter<br/>PadronPersistenceAdapter<br/>EleccionPersistenceAdapter"]:::infra
    end

    endpoint --> usecase
    usecase --> tx
    usecase --> puertos
    tx --> puertos
    tx --> dominio
    puertos --> dominio
    http -.->|implementa| puertos
    jpa -.->|implementa| puertos

    classDef http fill:#08427b,color:#fff,stroke:#052e56
    classDef app fill:#1168bd,color:#fff,stroke:#0b4884
    classDef dominio fill:#2d6a4f,color:#fff,stroke:#1b4332
    classDef puerto fill:#6b6b6b,color:#fff,stroke:#4a4a4a
    classDef infra fill:#8a4b08,color:#fff,stroke:#5c3205
```

- **Vertical Slice:** la petición, el caso de uso y la respuesta de una operación están en la misma carpeta.
- **Clean Architecture:** el dominio no conoce a nadie de fuera. El caso de uso solo conoce interfaces, y la
  infraestructura las implementa.
- **Transacciones:** `EmpadronarUseCase` llama a RENAP y a `AdminElectoralService` sin ninguna transacción abierta;
  cada escritura ocurre en `EmpadronarTransaccion`.

## Estados de la elección

```mermaid
stateDiagram-v2
    [*] --> CONFIGURACION
    CONFIGURACION --> PROGRAMADA : EleccionProgramada
    PROGRAMADA --> ABIERTA : EleccionAbierta
    ABIERTA --> CERRADA : EleccionCerrada
    CERRADA --> PUBLICADA : al recibir ResultadosDefinitivosPublicados
    PUBLICADA --> [*]
```

Las transiciones ocurren en `AdminElectoralService`. Las tres primeras las pide el administrador y publican el
evento indicado; la última la causa `VotingService`.
