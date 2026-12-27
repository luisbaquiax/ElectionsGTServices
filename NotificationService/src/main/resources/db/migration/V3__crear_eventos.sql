-- Consumidor idempotente: se inserta en la misma transacción que el efecto del evento.
-- Consume: CuentaRegistrada, PartidoEnviado, CandidaturaEnviada, RevisionResuelta y EmpadronamientoConfirmado.
CREATE TABLE notifications.processed_event (
    event_id     UUID         NOT NULL,
    consumer     VARCHAR(100) NOT NULL,                     -- nombre del listener
    processed_at TIMESTAMPTZ  NOT NULL DEFAULT now(),
    PRIMARY KEY (event_id, consumer)
);
-- No publica eventos, por eso no hay outbox_event.
