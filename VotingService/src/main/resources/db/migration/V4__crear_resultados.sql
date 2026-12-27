-- Escrutinio y publicación
CREATE TABLE voting.result_publication (
    election_id               BIGINT PRIMARY KEY,
    status                    VARCHAR(15) NOT NULL DEFAULT 'SIN_PUBLICAR',
    tallied_at                TIMESTAMPTZ NOT NULL,
    preliminary_published_at  TIMESTAMPTZ,
    definitive_published_at   TIMESTAMPTZ,
    CONSTRAINT ck_result_publication_status CHECK (status IN ('SIN_PUBLICAR', 'PRELIMINAR', 'DEFINITIVO'))
);

-- Votos consolidados por cargo, ámbito y candidatura (candidacy_id NULL = voto en blanco).
-- Los porcentajes (2 decimales) se calculan al consultar sobre el total del ámbito, incluidos los blancos.
CREATE TABLE voting.result_tally (
    id                BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    election_id       BIGINT      NOT NULL REFERENCES voting.result_publication (election_id),
    position          VARCHAR(12) NOT NULL,
    scope_level       VARCHAR(15) NOT NULL,
    department_code   CHAR(2),
    municipality_code CHAR(4),
    candidacy_id      BIGINT,
    votes             BIGINT      NOT NULL,
    CONSTRAINT ck_result_tally_position CHECK (position IN ('PRESIDENCIA', 'ALCALDIA')),
    CONSTRAINT ck_result_tally_scope CHECK (
        (scope_level = 'NACIONAL'     AND department_code IS NULL     AND municipality_code IS NULL     AND position = 'PRESIDENCIA')
        OR (scope_level = 'DEPARTAMENTAL' AND department_code IS NOT NULL AND municipality_code IS NULL AND position = 'PRESIDENCIA')
        OR (scope_level = 'MUNICIPAL'     AND department_code IS NOT NULL AND municipality_code IS NOT NULL)
    ),
    CONSTRAINT ck_result_tally_votes CHECK (votes >= 0)
);
CREATE UNIQUE INDEX ux_result_tally_scope ON voting.result_tally
    (election_id, position, scope_level, COALESCE(department_code, ''), COALESCE(municipality_code, ''), COALESCE(candidacy_id, 0));
