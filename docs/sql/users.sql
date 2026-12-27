-- UsersService: cuentas y autenticación
-- Base: bd_users · Usuario: svc_users
-- Ningún otro servicio lee ni escribe estas tablas. Los ids de otros servicios no llevan FK.
-- Diseño completo. Lo que se ejecuta está en Users/src/main/resources/db/migration.

CREATE SCHEMA IF NOT EXISTS users;

-- Cuentas. El perfil "representante de partido" NO es un rol: se deriva de ser quien registró un partido activo.
CREATE TABLE users.app_user (
    id            BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    username      VARCHAR(50)  NOT NULL,                   -- ciudadanos: su CUI; personal precargado: su usuario
    cui           CHAR(13),                                -- solo ciudadanos
    email         VARCHAR(254) NOT NULL,
    password_hash VARCHAR(100) NOT NULL,                   -- BCrypt/Argon2, nunca texto plano
    role          VARCHAR(30)  NOT NULL,
    active        BOOLEAN      NOT NULL DEFAULT TRUE,
    created_at    TIMESTAMPTZ  NOT NULL DEFAULT now(),
    CONSTRAINT uq_app_user_username UNIQUE (username),
    CONSTRAINT uq_app_user_cui UNIQUE (cui),               -- cada CUI puede tener una sola cuenta
    CONSTRAINT ck_app_user_role CHECK (role IN ('ADMINISTRADOR_ELECTORAL', 'REVISOR_ELECTORAL', 'CIUDADANO')),
    CONSTRAINT ck_app_user_cui_format CHECK (cui IS NULL OR cui ~ '^[0-9]{13}$'),
    CONSTRAINT ck_app_user_citizen_has_cui CHECK (role <> 'CIUDADANO' OR cui IS NOT NULL)
);

-- Outbox transaccional: el evento se guarda en la misma transacción que el cambio de negocio.
-- Un publicador programado envía los pendientes a RabbitMQ y marca published_at.
-- Publica: CuentaRegistrada. No consume eventos, por eso no hay processed_event.
CREATE TABLE users.outbox_event (
    id             UUID         PRIMARY KEY,                -- identificador único del evento (eventId)
    aggregate_type VARCHAR(50)  NOT NULL,
    aggregate_id   VARCHAR(50)  NOT NULL,
    event_type     VARCHAR(100) NOT NULL,
    event_version  INT          NOT NULL DEFAULT 1,         -- versión del contrato del evento
    routing_key    VARCHAR(150) NOT NULL,
    trace_id       VARCHAR(64),                             -- se propaga en los encabezados del mensaje
    payload        JSONB        NOT NULL,
    occurred_at    TIMESTAMPTZ  NOT NULL,
    created_at     TIMESTAMPTZ  NOT NULL DEFAULT now(),
    published_at   TIMESTAMPTZ,                             -- NULL = pendiente de publicar
    attempts       INT          NOT NULL DEFAULT 0,
    last_error     VARCHAR(500),
    CONSTRAINT ck_outbox_event_version CHECK (event_version > 0),
    CONSTRAINT ck_outbox_event_attempts CHECK (attempts >= 0)
);
CREATE INDEX ix_outbox_event_pending ON users.outbox_event (created_at) WHERE published_at IS NULL;
