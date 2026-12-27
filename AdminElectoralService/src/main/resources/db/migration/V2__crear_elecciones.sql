CREATE TABLE adminelectoral.election (
    id                              BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    code                            VARCHAR(30)  NOT NULL,
    name                            VARCHAR(150) NOT NULL,
    party_registration_deadline     TIMESTAMPTZ  NOT NULL,
    candidacy_registration_deadline TIMESTAMPTZ  NOT NULL,
    voter_registration_deadline     TIMESTAMPTZ  NOT NULL,
    voting_start                    TIMESTAMPTZ  NOT NULL,   -- fecha de referencia para la mayoría de edad
    voting_end                      TIMESTAMPTZ  NOT NULL,
    status                          VARCHAR(15)  NOT NULL DEFAULT 'CONFIGURACION',
    version                         BIGINT       NOT NULL DEFAULT 0,   -- bloqueo optimista
    created_at                      TIMESTAMPTZ  NOT NULL DEFAULT now(),
    updated_at                      TIMESTAMPTZ  NOT NULL DEFAULT now(),
    CONSTRAINT uq_election_code UNIQUE (code),
    CONSTRAINT ck_election_status CHECK (status IN ('CONFIGURACION', 'PROGRAMADA', 'ABIERTA', 'CERRADA', 'PUBLICADA')),
    CONSTRAINT ck_election_deadlines_order CHECK (
        party_registration_deadline < candidacy_registration_deadline
        AND candidacy_registration_deadline < voter_registration_deadline
        AND voter_registration_deadline <= voting_start
        AND voting_start < voting_end
    )
);

-- Solo puede existir una elección que no esté PUBLICADA.
CREATE UNIQUE INDEX ux_election_single_open ON adminelectoral.election ((TRUE)) WHERE status <> 'PUBLICADA';
