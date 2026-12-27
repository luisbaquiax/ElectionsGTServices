-- Reservas de lugar de la SAGA de empadronamiento. saga_id hace idempotentes reservar y liberar.
--   Reservar: insertar la fila y sumar 1 a occupied, en la misma transacción.
--   Liberar:  pasar de RESERVADA a LIBERADA y restar 1; si ya estaba LIBERADA no se resta otra vez.
--   Liberar antes de que llegue la reserva: se inserta LIBERADA sin mesa. La reserva tardía
--   encuentra ese saga_id y se rechaza, así que no queda un lugar ocupado sin empadronamiento.
-- No guarda el CUI: el ciudadano pertenece a PadronService.
CREATE TABLE adminelectoral.table_reservation (
    saga_id     UUID        PRIMARY KEY,
    election_id BIGINT      REFERENCES adminelectoral.election (id),
    table_id    BIGINT      REFERENCES adminelectoral.polling_table (id),
    status      VARCHAR(10) NOT NULL,
    reserved_at TIMESTAMPTZ,
    released_at TIMESTAMPTZ,
    CONSTRAINT ck_table_reservation_status CHECK (status IN ('RESERVADA', 'LIBERADA')),
    CONSTRAINT ck_table_reservation_data CHECK (
        (status = 'RESERVADA' AND election_id IS NOT NULL AND table_id IS NOT NULL
            AND reserved_at IS NOT NULL AND released_at IS NULL)
        OR (status = 'LIBERADA' AND released_at IS NOT NULL
            AND (table_id IS NULL) = (reserved_at IS NULL)
            AND (table_id IS NULL OR election_id IS NOT NULL))
    )
);
CREATE INDEX ix_table_reservation_table ON adminelectoral.table_reservation (table_id, status);
