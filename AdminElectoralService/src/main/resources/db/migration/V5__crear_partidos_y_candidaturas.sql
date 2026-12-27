-- Partidos
CREATE TABLE adminelectoral.party (
    id                    BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    election_id           BIGINT       NOT NULL,
    name                  VARCHAR(100) NOT NULL,
    acronym               VARCHAR(10)  NOT NULL,
    phone                 CHAR(8)      NOT NULL,
    representative_cui    CHAR(13)     NOT NULL,
    logo_file_id          BIGINT       NOT NULL,            -- módulo files (sin FK)
    documentation_file_id BIGINT       NOT NULL,
    status                VARCHAR(12)  NOT NULL DEFAULT 'PENDIENTE',
    version               BIGINT       NOT NULL DEFAULT 0,
    created_at            TIMESTAMPTZ  NOT NULL DEFAULT now(),
    updated_at            TIMESTAMPTZ  NOT NULL DEFAULT now(),
    CONSTRAINT uq_party_id_election UNIQUE (id, election_id),   -- permite la FK compuesta de candidatura
    CONSTRAINT ck_party_status CHECK (status IN ('PENDIENTE', 'OBSERVADO', 'RECHAZADO', 'APROBADO')),
    CONSTRAINT ck_party_phone CHECK (phone ~ '^[0-9]{8}$'),
    CONSTRAINT ck_party_rep_cui CHECK (representative_cui ~ '^[0-9]{13}$'),
    CONSTRAINT ck_party_name_not_blank CHECK (btrim(name) <> ''),
    CONSTRAINT ck_party_acronym_not_blank CHECK (btrim(acronym) <> '')
);
-- "Activo" = no RECHAZADO. Unicidad sin distinguir mayúsculas ni espacios al inicio o final.
CREATE UNIQUE INDEX ux_party_active_name    ON adminelectoral.party (election_id, lower(btrim(name)))    WHERE status <> 'RECHAZADO';
CREATE UNIQUE INDEX ux_party_active_acronym ON adminelectoral.party (election_id, lower(btrim(acronym))) WHERE status <> 'RECHAZADO';
CREATE UNIQUE INDEX ux_party_active_representative ON adminelectoral.party (election_id, representative_cui) WHERE status <> 'RECHAZADO';
CREATE INDEX ix_party_election_status ON adminelectoral.party (election_id, status);

-- Candidaturas
CREATE TABLE adminelectoral.candidacy (
    id                     BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    election_id            BIGINT      NOT NULL,
    party_id               BIGINT      NOT NULL,
    citizen_cui            CHAR(13)    NOT NULL,
    candidate_name         VARCHAR(200) NOT NULL,          -- tomado de RENAP al inscribir o corregir
    position               VARCHAR(12) NOT NULL,
    municipality_code      CHAR(4),                          -- solo ALCALDIA
    photo_file_id          BIGINT      NOT NULL,
    legal_document_file_id BIGINT      NOT NULL,
    status                 VARCHAR(12) NOT NULL DEFAULT 'PENDIENTE',
    version                BIGINT      NOT NULL DEFAULT 0,
    created_at             TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at             TIMESTAMPTZ NOT NULL DEFAULT now(),
    -- El partido pertenece a la misma elección que la candidatura.
    CONSTRAINT fk_candidacy_party FOREIGN KEY (party_id, election_id)
        REFERENCES adminelectoral.party (id, election_id),
    CONSTRAINT ck_candidacy_status CHECK (status IN ('PENDIENTE', 'OBSERVADO', 'RECHAZADO', 'APROBADO')),
    CONSTRAINT ck_candidacy_position CHECK (position IN ('PRESIDENCIA', 'ALCALDIA')),
    CONSTRAINT ck_candidacy_municipality CHECK (
        (position = 'ALCALDIA'    AND municipality_code IS NOT NULL AND municipality_code ~ '^[0-9]{4}$')
        OR (position = 'PRESIDENCIA' AND municipality_code IS NULL)
    ),
    CONSTRAINT ck_candidacy_cui CHECK (citizen_cui ~ '^[0-9]{13}$'),
    CONSTRAINT ck_candidacy_name_not_blank CHECK (btrim(candidate_name) <> '')
);
-- Reglas de unicidad sobre candidaturas activas (no RECHAZADAS).
CREATE UNIQUE INDEX ux_candidacy_active_citizen ON adminelectoral.candidacy (election_id, citizen_cui) WHERE status <> 'RECHAZADO';
CREATE UNIQUE INDEX ux_candidacy_active_president ON adminelectoral.candidacy (election_id, party_id)
    WHERE position = 'PRESIDENCIA' AND status <> 'RECHAZADO';
CREATE UNIQUE INDEX ux_candidacy_active_mayor ON adminelectoral.candidacy (election_id, party_id, municipality_code)
    WHERE position = 'ALCALDIA' AND status <> 'RECHAZADO';
CREATE INDEX ix_candidacy_filters ON adminelectoral.candidacy (election_id, status, position, municipality_code);
CREATE INDEX ix_candidacy_party ON adminelectoral.candidacy (party_id);

-- Historial de revisiones (mismo mecanismo para partidos y candidaturas)
CREATE TABLE adminelectoral.review_history (
    id              BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    party_id        BIGINT      REFERENCES adminelectoral.party (id),
    candidacy_id    BIGINT      REFERENCES adminelectoral.candidacy (id),
    previous_status VARCHAR(12),                              -- NULL en la solicitud nueva
    new_status      VARCHAR(12) NOT NULL,
    reason          VARCHAR(500),
    actor_user_id   BIGINT      NOT NULL,                     -- Users (sin FK)
    acted_at        TIMESTAMPTZ NOT NULL DEFAULT now(),
    CONSTRAINT ck_review_history_target CHECK ((party_id IS NOT NULL)::int + (candidacy_id IS NOT NULL)::int = 1),
    CONSTRAINT ck_review_history_status CHECK (
        new_status IN ('PENDIENTE', 'OBSERVADO', 'RECHAZADO', 'APROBADO')
        AND (previous_status IS NULL OR previous_status IN ('PENDIENTE', 'OBSERVADO', 'RECHAZADO', 'APROBADO'))
    ),
    CONSTRAINT ck_review_history_reason CHECK (new_status NOT IN ('OBSERVADO', 'RECHAZADO') OR btrim(coalesce(reason, '')) <> '')
);
CREATE INDEX ix_review_history_party ON adminelectoral.review_history (party_id, acted_at);
CREATE INDEX ix_review_history_candidacy ON adminelectoral.review_history (candidacy_id, acted_at);
