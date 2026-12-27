-- VotingService: papeleta, emisión, participación, escrutinio y resultados
-- Base: bd_voting · Usuario: svc_voting
-- Ningún otro servicio lee ni escribe estas tablas. Los ids de otros servicios no llevan FK.

CREATE SCHEMA IF NOT EXISTS voting;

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

-- Outbox transaccional: el evento se guarda en la misma transacción que el cambio de negocio.
-- Un publicador programado envía los pendientes a RabbitMQ y marca published_at.
-- Publica: ResultadosDefinitivosPublicados. Emitir un voto NO inserta aquí: guardar en la misma
-- transacción al ciudadano o sus selecciones rompería la privacidad del voto.
CREATE TABLE voting.outbox_event (
    id             UUID         PRIMARY KEY,                -- identificador único del evento (eventId)
    aggregate_type VARCHAR(50)  NOT NULL,
    aggregate_id   VARCHAR(50)  NOT NULL,
    event_type     VARCHAR(100) NOT NULL,
    event_version  INT          NOT NULL DEFAULT 1,         -- versión del contrato del evento
    routing_key    VARCHAR(150) NOT NULL,
    trace_id       VARCHAR(64),                             -- se propaga en los encabezados del mensaje
    payload        JSONB        NOT NULL,
    occurred_at    TIMESTAMPTZ  NOT NULL,
    created_at     TIMESTAMPTZ  NOT NULL DEFAULT now(),
    published_at   TIMESTAMPTZ,                             -- NULL = pendiente de publicar
    attempts       INT          NOT NULL DEFAULT 0,
    last_error     VARCHAR(500),
    CONSTRAINT ck_outbox_event_version CHECK (event_version > 0),
    CONSTRAINT ck_outbox_event_attempts CHECK (attempts >= 0)
);
CREATE INDEX ix_outbox_event_pending ON voting.outbox_event (created_at) WHERE published_at IS NULL;

-- Consumidor idempotente: se inserta en la misma transacción que el efecto del evento.
-- Consume: EleccionProgramada, EleccionAbierta, EleccionCerrada y EmpadronamientoConfirmado.
CREATE TABLE voting.processed_event (
    event_id     UUID         NOT NULL,
    consumer     VARCHAR(100) NOT NULL,                     -- nombre del listener
    processed_at TIMESTAMPTZ  NOT NULL DEFAULT now(),
    PRIMARY KEY (event_id, consumer)
);
