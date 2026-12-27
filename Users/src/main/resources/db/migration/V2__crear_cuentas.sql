-- Cuentas. El perfil "representante de partido" NO es un rol: se deriva de ser quien registró un partido activo.
CREATE TABLE users.app_user (
    id            BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    username      VARCHAR(50)  NOT NULL,                   -- ciudadanos: su CUI; personal precargado: su usuario
    cui           CHAR(13),                                -- solo ciudadanos
    email         VARCHAR(254) NOT NULL,
    password_hash VARCHAR(100) NOT NULL,                   -- BCrypt/Argon2, nunca texto plano
    role          VARCHAR(30)  NOT NULL,
    active        BOOLEAN      NOT NULL DEFAULT TRUE,
    created_at    TIMESTAMPTZ  NOT NULL DEFAULT now(),
    CONSTRAINT uq_app_user_username UNIQUE (username),
    CONSTRAINT uq_app_user_cui UNIQUE (cui),               -- cada CUI puede tener una sola cuenta
    CONSTRAINT ck_app_user_role CHECK (role IN ('ADMINISTRADOR_ELECTORAL', 'REVISOR_ELECTORAL', 'CIUDADANO')),
    CONSTRAINT ck_app_user_cui_format CHECK (cui IS NULL OR cui ~ '^[0-9]{13}$'),
    CONSTRAINT ck_app_user_citizen_has_cui CHECK (role <> 'CIUDADANO' OR cui IS NOT NULL)
);
