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
