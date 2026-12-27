-- AdminElectoralService (monolito): elecciones, centros, mesas, partidos, candidaturas y archivos
-- Base: bd_adminelectoral · Usuario: svc_adminelectoral
-- Ningún otro servicio lee ni escribe estas tablas. Los ids de otros servicios no llevan FK.
-- Diseño completo. Lo que se ejecuta está en AdminElectoralService/src/main/resources/db/migration.

CREATE SCHEMA IF NOT EXISTS shared;
CREATE SCHEMA IF NOT EXISTS adminelectoral;
CREATE SCHEMA IF NOT EXISTS files;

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

-- Centros y mesas
CREATE TABLE adminelectoral.polling_center (
    id              BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    election_id     BIGINT       NOT NULL,                  -- elección de este mismo servicio
    code            VARCHAR(30)  NOT NULL,
    name            VARCHAR(150) NOT NULL,
    address         VARCHAR(250) NOT NULL,
    department_code CHAR(2)      NOT NULL,                  -- catálogo RENAP
    department_name VARCHAR(100) NOT NULL,                  -- nombre en RENAP al crear o modificar el centro
    municipality_code CHAR(4)    NOT NULL,                  -- catálogo RENAP; se valida que pertenezca al departamento
    municipality_name VARCHAR(100) NOT NULL,
    created_at      TIMESTAMPTZ  NOT NULL DEFAULT now(),
    CONSTRAINT uq_polling_center_code UNIQUE (election_id, code),
    CONSTRAINT ck_polling_center_dep CHECK (department_code ~ '^[0-9]{2}$'),
    CONSTRAINT ck_polling_center_mun CHECK (municipality_code ~ '^[0-9]{4}$')
);
CREATE INDEX ix_polling_center_municipality ON adminelectoral.polling_center (election_id, municipality_code);

CREATE TABLE adminelectoral.polling_table (
    id         BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    center_id  BIGINT      NOT NULL REFERENCES adminelectoral.polling_center (id) ON DELETE CASCADE,
    code       VARCHAR(30) NOT NULL,
    capacity   INT         NOT NULL,
    occupied   INT         NOT NULL DEFAULT 0,
    CONSTRAINT uq_polling_table_code UNIQUE (center_id, code),
    CONSTRAINT ck_polling_table_capacity CHECK (capacity > 0),
    -- Última barrera ante concurrencia: la base de datos nunca permite exceder la capacidad.
    CONSTRAINT ck_polling_table_occupied CHECK (occupied >= 0 AND occupied <= capacity)
);
-- Reservar y liberar bloquean la fila de la mesa; el CHECK impide exceder la capacidad.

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
-- Solo referencias y metadatos; el contenido vive en el servicio externo de almacenamiento.
CREATE TABLE files.stored_file (
    id               BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    bucket           VARCHAR(63)  NOT NULL,
    object_key       VARCHAR(255) NOT NULL,
    original_name    VARCHAR(255) NOT NULL,
    content_type     VARCHAR(100) NOT NULL,
    size_bytes       BIGINT       NOT NULL,
    visibility       VARCHAR(10)  NOT NULL DEFAULT 'PRIVATE',
    uploaded_by_user_id BIGINT    NOT NULL,                   -- Users (sin FK)
    created_at       TIMESTAMPTZ  NOT NULL DEFAULT now(),
    CONSTRAINT uq_stored_file_object UNIQUE (bucket, object_key),
    CONSTRAINT ck_stored_file_visibility CHECK (visibility IN ('PUBLIC', 'PRIVATE')),
    -- Imágenes PNG/JPEG hasta 2 MB; PDF hasta 5 MB.
    CONSTRAINT ck_stored_file_type_size CHECK (
        (content_type IN ('image/png', 'image/jpeg') AND size_bytes > 0 AND size_bytes <= 2097152)
        OR (content_type = 'application/pdf' AND size_bytes > 0 AND size_bytes <= 5242880)
    )
);

-- Outbox transaccional: el evento se guarda en la misma transacción que el cambio de negocio.
-- Un publicador programado envía los pendientes a RabbitMQ y marca published_at.
-- Publica: EleccionProgramada, EleccionAbierta, EleccionCerrada, RevisionResuelta,
--          PartidoEnviado y CandidaturaEnviada.
CREATE TABLE shared.outbox_event (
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
CREATE INDEX ix_outbox_event_pending ON shared.outbox_event (created_at) WHERE published_at IS NULL;

-- Consumidor idempotente: se inserta en la misma transacción que el efecto del evento.
-- Consume: ResultadosDefinitivosPublicados.
CREATE TABLE shared.processed_event (
    event_id     UUID         NOT NULL,
    consumer     VARCHAR(100) NOT NULL,                     -- nombre del listener
    processed_at TIMESTAMPTZ  NOT NULL DEFAULT now(),
    PRIMARY KEY (event_id, consumer)
);
