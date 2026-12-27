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
