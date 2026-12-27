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
