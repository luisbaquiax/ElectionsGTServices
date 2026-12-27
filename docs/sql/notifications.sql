-- NotificationService: registro y envío de correos
-- Base: bd_notifications · Usuario: svc_notifications
-- Ningún otro servicio lee ni escribe estas tablas. Los ids de otros servicios no llevan FK.

CREATE SCHEMA IF NOT EXISTS notifications;

CREATE TABLE notifications.notification (
    id               BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    event_id         UUID         NOT NULL,                   -- evento que la originó
    recipient_cui    CHAR(13),                                -- para pedir el correo a UsersService
    recipient_email  VARCHAR(254),                            -- NULL mientras UsersService no responda
    procedure_type   VARCHAR(30)  NOT NULL,
    reference_id     BIGINT       NOT NULL,                   -- id de la cuenta, partido, candidatura o empadronamiento
    procedure_status VARCHAR(20)  NOT NULL,                   -- estado informado (APROBADO, OBSERVADO, REGISTRADO...)
    reason           VARCHAR(500),
    subject          VARCHAR(150) NOT NULL,                   -- el HTML no se guarda: se genera en cada envío
    data             JSONB        NOT NULL,                   -- datos de la plantilla; nunca selecciones de voto
    send_status      VARCHAR(10)  NOT NULL DEFAULT 'PENDIENTE',
    attempts         INT          NOT NULL DEFAULT 0,
    last_attempt_at  TIMESTAMPTZ,
    next_attempt_at  TIMESTAMPTZ  DEFAULT now(),              -- espera creciente; NULL si ya no se reintenta
    last_error       VARCHAR(500),
    trace_id         VARCHAR(64),
    created_at       TIMESTAMPTZ  NOT NULL DEFAULT now(),
    sent_at          TIMESTAMPTZ,
    CONSTRAINT uq_notification_event UNIQUE (event_id),       -- un evento repetido no crea otro registro
    CONSTRAINT ck_notification_recipient CHECK (recipient_cui IS NOT NULL OR recipient_email IS NOT NULL),
    CONSTRAINT ck_notification_cui CHECK (recipient_cui IS NULL OR recipient_cui ~ '^[0-9]{13}$'),
    CONSTRAINT ck_notification_type CHECK (procedure_type IN
        ('CUENTA', 'PARTIDO', 'CANDIDATURA', 'EMPADRONAMIENTO')),
    CONSTRAINT ck_notification_send_status CHECK (send_status IN ('PENDIENTE', 'ENVIADA', 'FALLIDA')),
    CONSTRAINT ck_notification_attempts CHECK (attempts >= 0),
    CONSTRAINT ck_notification_sent CHECK (
        (send_status = 'ENVIADA') = (sent_at IS NOT NULL)
        AND (send_status <> 'ENVIADA' OR recipient_email IS NOT NULL))
);
CREATE INDEX ix_notification_send_status ON notifications.notification (send_status, created_at);
CREATE INDEX ix_notification_pending ON notifications.notification (next_attempt_at)
    WHERE send_status = 'PENDIENTE';

-- Consumidor idempotente: se inserta en la misma transacción que el efecto del evento.
-- Consume: CuentaRegistrada, PartidoEnviado, CandidaturaEnviada, RevisionResuelta y EmpadronamientoConfirmado.
CREATE TABLE notifications.processed_event (
    event_id     UUID         NOT NULL,
    consumer     VARCHAR(100) NOT NULL,                     -- nombre del listener
    processed_at TIMESTAMPTZ  NOT NULL DEFAULT now(),
    PRIMARY KEY (event_id, consumer)
);
-- No publica eventos, por eso no hay outbox_event.
