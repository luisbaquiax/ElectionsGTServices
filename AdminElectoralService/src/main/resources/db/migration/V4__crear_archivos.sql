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
