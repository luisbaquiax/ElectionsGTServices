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
