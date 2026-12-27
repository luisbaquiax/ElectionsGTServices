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
