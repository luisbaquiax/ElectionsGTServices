-- PadronService: padrón y SAGA de empadronamiento
-- Base: bd_padron · Usuario: svc_padron
-- Ningún otro servicio lee ni escribe estas tablas. Los ids de otros servicios no llevan FK.

CREATE SCHEMA IF NOT EXISTS padron;

-- Copia local de la elección, creada por EleccionProgramada. Que exista habilita el empadronamiento
-- hasta la fecha límite. AdminElectoralService vuelve a comprobar el estado PROGRAMADA al reservar.
CREATE TABLE padron.election_ref (
    election_id                 BIGINT       PRIMARY KEY,       -- id de AdminElectoralService
    code                        VARCHAR(30)  NOT NULL,
    name                        VARCHAR(150) NOT NULL,
    voter_registration_deadline TIMESTAMPTZ  NOT NULL,
    voting_start                TIMESTAMPTZ  NOT NULL,          -- referencia para la mayoría de edad
    received_at                 TIMESTAMPTZ  NOT NULL DEFAULT now(),
    CONSTRAINT uq_election_ref_code UNIQUE (code),
    CONSTRAINT ck_election_ref_dates CHECK (voter_registration_deadline <= voting_start)
);

-- Ejecuciones de la SAGA.
--   INICIADA    -> en curso; el lugar puede estar reservado
--   COMPENSANDO -> falló o quedó incierta la reserva; falta confirmar la liberación
--   COMPLETADA  -> reserva y padrón vigentes
--   COMPENSADA  -> el lugar quedó liberado
--   FALLIDA     -> terminó sin ningún lugar reservado: no hay nada que compensar
CREATE TABLE padron.registration_saga (
    id              UUID         PRIMARY KEY,                   -- saga_id que recibe AdminElectoralService
    election_id     BIGINT       NOT NULL REFERENCES padron.election_ref (election_id),
    citizen_cui     CHAR(13)     NOT NULL,
    status          VARCHAR(12)  NOT NULL DEFAULT 'INICIADA',
    current_step    VARCHAR(20)  NOT NULL DEFAULT 'VALIDAR_SOLICITUD',
    table_id        BIGINT,                                     -- mesa reservada (AdminElectoralService, sin FK)
    failure_code    VARCHAR(80),                                -- código estable, por ejemplo sin-cupo
    failure_reason  VARCHAR(500),
    attempts        INT          NOT NULL DEFAULT 0,            -- intentos de recuperación o compensación
    next_attempt_at TIMESTAMPTZ,                                -- cuándo debe retomarla el proceso programado
    trace_id        VARCHAR(64),
    version         BIGINT       NOT NULL DEFAULT 0,            -- bloqueo optimista
    started_at      TIMESTAMPTZ  NOT NULL DEFAULT now(),
    updated_at      TIMESTAMPTZ  NOT NULL DEFAULT now(),
    finished_at     TIMESTAMPTZ,
    CONSTRAINT ck_registration_saga_cui CHECK (citizen_cui ~ '^[0-9]{13}$'),
    CONSTRAINT ck_registration_saga_status CHECK (
        status IN ('INICIADA', 'COMPENSANDO', 'COMPLETADA', 'COMPENSADA', 'FALLIDA')),
    CONSTRAINT ck_registration_saga_step CHECK (current_step IN (
        'VALIDAR_SOLICITUD', 'VALIDAR_RENAP', 'RESERVAR_LUGAR', 'REGISTRAR_PADRON',
        'CONFIRMAR', 'LIBERAR_LUGAR')),
    CONSTRAINT ck_registration_saga_attempts CHECK (attempts >= 0),
    CONSTRAINT ck_registration_saga_finished CHECK (
        (status IN ('INICIADA', 'COMPENSANDO')) = (finished_at IS NULL)),
    CONSTRAINT ck_registration_saga_failure CHECK (
        status IN ('INICIADA', 'COMPLETADA') OR failure_code IS NOT NULL)
);
-- Un ciudadano no puede tener dos solicitudes en curso para la misma elección.
CREATE UNIQUE INDEX ux_registration_saga_active ON padron.registration_saga (election_id, citizen_cui)
    WHERE status IN ('INICIADA', 'COMPENSANDO');
CREATE INDEX ix_registration_saga_pending ON padron.registration_saga (next_attempt_at)
    WHERE status IN ('INICIADA', 'COMPENSANDO');
CREATE INDEX ix_registration_saga_citizen ON padron.registration_saga (citizen_cui, started_at);
CREATE INDEX ix_registration_saga_status ON padron.registration_saga (election_id, status, started_at);

-- Pasos ejecutados, para consultar la SAGA. Solo se agregan filas.
CREATE TABLE padron.registration_saga_step (
    id          BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    saga_id     UUID         NOT NULL REFERENCES padron.registration_saga (id),
    step        VARCHAR(20)  NOT NULL,
    outcome     VARCHAR(10)  NOT NULL,                          -- INCIERTO: no hubo respuesta a tiempo
    detail      VARCHAR(500),                                   -- sin datos personales
    occurred_at TIMESTAMPTZ  NOT NULL DEFAULT now(),
    CONSTRAINT ck_registration_saga_step_name CHECK (step IN (
        'VALIDAR_SOLICITUD', 'VALIDAR_RENAP', 'RESERVAR_LUGAR', 'REGISTRAR_PADRON',
        'CONFIRMAR', 'LIBERAR_LUGAR')),
    CONSTRAINT ck_registration_saga_step_outcome CHECK (outcome IN ('EXITOSO', 'FALLIDO', 'INCIERTO'))
);
CREATE INDEX ix_registration_saga_step_saga ON padron.registration_saga_step (saga_id, id);

-- Padrón. Se inserta en la misma transacción que marca la SAGA como COMPLETADA.
CREATE TABLE padron.voter_registration (
    id                BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    saga_id           UUID         NOT NULL REFERENCES padron.registration_saga (id),
    election_id       BIGINT       NOT NULL REFERENCES padron.election_ref (election_id),
    citizen_cui       CHAR(13)     NOT NULL,
    table_id          BIGINT       NOT NULL,                    -- AdminElectoralService (sin FK)
    table_code        VARCHAR(30)  NOT NULL,                    -- datos de la mesa al momento de la reserva
    center_code       VARCHAR(30)  NOT NULL,
    center_name       VARCHAR(150) NOT NULL,
    center_address    VARCHAR(250) NOT NULL,
    department_code   CHAR(2)      NOT NULL,
    municipality_code CHAR(4)      NOT NULL,                    -- residencia verificada en RENAP
    enabled           BOOLEAN      NOT NULL,                    -- habilitación verificada en RENAP
    verified_at       TIMESTAMPTZ  NOT NULL,
    registered_at     TIMESTAMPTZ  NOT NULL DEFAULT now(),
    CONSTRAINT uq_voter_registration UNIQUE (election_id, citizen_cui),   -- un empadronamiento por elección
    CONSTRAINT uq_voter_registration_saga UNIQUE (saga_id),
    CONSTRAINT ck_voter_registration_cui CHECK (citizen_cui ~ '^[0-9]{13}$'),
    CONSTRAINT ck_voter_registration_dep CHECK (department_code ~ '^[0-9]{2}$'),
    CONSTRAINT ck_voter_registration_mun CHECK (municipality_code ~ '^[0-9]{4}$')
);
CREATE INDEX ix_voter_registration_table ON padron.voter_registration (table_id);
CREATE INDEX ix_voter_registration_municipality ON padron.voter_registration (election_id, municipality_code);

-- Outbox transaccional: el evento se guarda en la misma transacción que el cambio de negocio.
-- Un publicador programado envía los pendientes a RabbitMQ y marca published_at.
-- Publica: EmpadronamientoConfirmado.
CREATE TABLE padron.outbox_event (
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
CREATE INDEX ix_outbox_event_pending ON padron.outbox_event (created_at) WHERE published_at IS NULL;

-- Consumidor idempotente: se inserta en la misma transacción que el efecto del evento.
-- Consume: EleccionProgramada.
CREATE TABLE padron.processed_event (
    event_id     UUID         NOT NULL,
    consumer     VARCHAR(100) NOT NULL,                     -- nombre del listener
    processed_at TIMESTAMPTZ  NOT NULL DEFAULT now(),
    PRIMARY KEY (event_id, consumer)
);
