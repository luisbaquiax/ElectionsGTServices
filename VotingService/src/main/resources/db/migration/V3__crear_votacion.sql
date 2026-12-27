-- Participación (QUIÉN votó)
CREATE TABLE voting.participation (
    id          BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    election_id BIGINT      NOT NULL,
    citizen_cui CHAR(13)    NOT NULL,
    table_id    BIGINT      NOT NULL,                        -- AdminElectoralService (sin FK)
    voted_at    TIMESTAMPTZ NOT NULL DEFAULT now(),
    CONSTRAINT uq_participation UNIQUE (election_id, citizen_cui),   -- una sola participación por ciudadano y elección
    CONSTRAINT ck_participation_cui CHECK (citizen_cui ~ '^[0-9]{13}$')
);
CREATE INDEX ix_participation_table ON voting.participation (election_id, table_id);

-- Papeleta (QUÉ se votó)
-- Sin ciudadano, sin mesa y sin marca de tiempo: nada permite relacionarla con una participación.
CREATE TABLE voting.ballot (
    id                UUID    PRIMARY KEY DEFAULT gen_random_uuid(),
    election_id       BIGINT  NOT NULL,
    municipality_code CHAR(4) NOT NULL,
    CONSTRAINT ck_ballot_mun CHECK (municipality_code ~ '^[0-9]{4}$')
);
CREATE INDEX ix_ballot_municipality ON voting.ballot (election_id, municipality_code);

CREATE TABLE voting.ballot_selection (
    ballot_id    UUID        NOT NULL REFERENCES voting.ballot (id),
    position     VARCHAR(12) NOT NULL,
    candidacy_id BIGINT,                                    -- AdminElectoralService (sin FK); NULL = voto en blanco
    is_blank     BOOLEAN     NOT NULL,
    PRIMARY KEY (ballot_id, position),                      -- exactamente una opción por cargo
    CONSTRAINT ck_ballot_selection_position CHECK (position IN ('PRESIDENCIA', 'ALCALDIA')),
    CONSTRAINT ck_ballot_selection_blank CHECK (is_blank = (candidacy_id IS NULL))
);
CREATE INDEX ix_ballot_selection_candidacy ON voting.ballot_selection (candidacy_id);

-- Una papeleta aceptada no puede editarse ni eliminarse (TRUNCATE no dispara estos triggers: útil para limpiar pruebas).
CREATE FUNCTION voting.forbid_mutation() RETURNS trigger LANGUAGE plpgsql AS $$
BEGIN
    RAISE EXCEPTION 'Los registros de % son inmutables (%).', TG_TABLE_NAME, TG_OP USING ERRCODE = 'restrict_violation';
END;
$$;
CREATE TRIGGER trg_participation_immutable      BEFORE UPDATE OR DELETE ON voting.participation      FOR EACH ROW EXECUTE FUNCTION voting.forbid_mutation();
CREATE TRIGGER trg_ballot_immutable             BEFORE UPDATE OR DELETE ON voting.ballot             FOR EACH ROW EXECUTE FUNCTION voting.forbid_mutation();
CREATE TRIGGER trg_ballot_selection_immutable   BEFORE UPDATE OR DELETE ON voting.ballot_selection  FOR EACH ROW EXECUTE FUNCTION voting.forbid_mutation();
