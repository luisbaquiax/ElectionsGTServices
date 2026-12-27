-- Copias locales alimentadas por eventos. Votar no depende de que otro servicio responda.

-- EleccionProgramada la crea; EleccionAbierta y EleccionCerrada cambian su estado.
-- Votar la bloquea con FOR SHARE y el cierre con FOR UPDATE: el escrutinio espera a los votos en curso.
CREATE TABLE voting.election_ref (
    election_id  BIGINT       PRIMARY KEY,                    -- id de AdminElectoralService
    code         VARCHAR(30)  NOT NULL,
    name         VARCHAR(150) NOT NULL,
    status       VARCHAR(12)  NOT NULL DEFAULT 'PROGRAMADA',
    voting_start TIMESTAMPTZ  NOT NULL,
    voting_end   TIMESTAMPTZ  NOT NULL,
    updated_at   TIMESTAMPTZ  NOT NULL DEFAULT now(),
    CONSTRAINT uq_election_ref_code UNIQUE (code),
    CONSTRAINT ck_election_ref_status CHECK (status IN ('PROGRAMADA', 'ABIERTA', 'CERRADA')),
    CONSTRAINT ck_election_ref_dates CHECK (voting_start < voting_end)
);

-- Municipios con centros de votación y sus nombres, para resultados y participación (EleccionProgramada).
CREATE TABLE voting.municipality_ref (
    election_id       BIGINT       NOT NULL REFERENCES voting.election_ref (election_id),
    municipality_code CHAR(4)      NOT NULL,
    municipality_name VARCHAR(100) NOT NULL,
    department_code   CHAR(2)      NOT NULL,
    department_name   VARCHAR(100) NOT NULL,
    PRIMARY KEY (election_id, municipality_code),
    CONSTRAINT ck_municipality_ref_mun CHECK (municipality_code ~ '^[0-9]{4}$'),
    CONSTRAINT ck_municipality_ref_dep CHECK (department_code ~ '^[0-9]{2}$')
);

-- Papeleta congelada: candidaturas aprobadas al programar la elección (EleccionProgramada).
CREATE TABLE voting.candidacy_ref (
    candidacy_id      BIGINT       PRIMARY KEY,               -- id de AdminElectoralService
    election_id       BIGINT       NOT NULL REFERENCES voting.election_ref (election_id),
    position          VARCHAR(12)  NOT NULL,
    municipality_code CHAR(4),                                -- solo ALCALDIA
    candidate_name    VARCHAR(200) NOT NULL,
    party_name        VARCHAR(100) NOT NULL,
    party_acronym     VARCHAR(10)  NOT NULL,
    photo_file_id     BIGINT       NOT NULL,                  -- archivo en AdminElectoralService
    CONSTRAINT ck_candidacy_ref_position CHECK (position IN ('PRESIDENCIA', 'ALCALDIA')),
    CONSTRAINT ck_candidacy_ref_municipality CHECK (
        (position = 'ALCALDIA' AND municipality_code IS NOT NULL AND municipality_code ~ '^[0-9]{4}$')
        OR (position = 'PRESIDENCIA' AND municipality_code IS NULL))
);
CREATE INDEX ix_candidacy_ref_ballot ON voting.candidacy_ref (election_id, position, municipality_code);

-- Copia del padrón (EmpadronamientoConfirmado). Sin FK a election_ref: los eventos vienen de
-- productores distintos y pueden llegar en cualquier orden.
CREATE TABLE voting.voter_ref (
    election_id       BIGINT      NOT NULL,
    citizen_cui       CHAR(13)    NOT NULL,
    table_id          BIGINT      NOT NULL,
    municipality_code CHAR(4)     NOT NULL,
    received_at       TIMESTAMPTZ NOT NULL DEFAULT now(),
    PRIMARY KEY (election_id, citizen_cui),
    CONSTRAINT ck_voter_ref_cui CHECK (citizen_cui ~ '^[0-9]{13}$'),
    CONSTRAINT ck_voter_ref_mun CHECK (municipality_code ~ '^[0-9]{4}$')
);
CREATE INDEX ix_voter_ref_municipality ON voting.voter_ref (election_id, municipality_code);
