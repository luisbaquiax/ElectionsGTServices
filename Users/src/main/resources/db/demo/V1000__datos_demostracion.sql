-- Cuentas ficticias de demostración: 1 administrador, 2 revisores y 50 ciudadanos.
-- Solo se carga con el perfil "demo-datos". Los ids son fijos y coinciden con los de los demás servicios:
-- cuenta del ciudadano n = n + 3; mesa, partido y candidatura con el mismo número en todas las bases.
--
-- Los CUI existen en el RENAP simulado: son adultos habilitados.
-- Contraseñas: admin -> admin-demo-2027; revisor1 y revisor2 -> revisor-demo-2027;
--              ciudadanos -> ciudadano-demo-2027 (su usuario es el CUI).
-- No pasan por eventos: cada servicio carga sus propias copias.

-- Todas las fechas parten del mismo instante: DEMO_FECHA_BASE o el inicio del día en Guatemala.
CREATE TEMP TABLE demo_base ON COMMIT DROP AS
SELECT coalesce(nullif('${demo_fecha_base}', '')::timestamptz,
                date_trunc('day', now(), 'America/Guatemala')) AS dia;

INSERT INTO users.app_user (id, username, email, password_hash, role, created_at)
OVERRIDING SYSTEM VALUE
SELECT p.id, p.usuario, p.usuario || '@example.com', p.clave, p.rol, b.dia - interval '90 days'
FROM demo_base b
CROSS JOIN (VALUES
    (1, 'admin',    '$2a$10$UUWwhLKZjWxgpJgV3phBq.saP6n2gRiEOr6y0qqXjrDLWb/A3DS7y', 'ADMINISTRADOR_ELECTORAL'),
    (2, 'revisor1', '$2a$10$DNqsy1Nxi8PAH42osR5jYOSG4Ea3cdggc8q64CQDwf4ULlgCT2QkO', 'REVISOR_ELECTORAL'),
    (3, 'revisor2', '$2a$10$DNqsy1Nxi8PAH42osR5jYOSG4Ea3cdggc8q64CQDwf4ULlgCT2QkO', 'REVISOR_ELECTORAL')
) AS p (id, usuario, clave, rol);

INSERT INTO users.app_user (id, username, cui, email, password_hash, role, created_at)
OVERRIDING SYSTEM VALUE
SELECT c.n + 3, c.cui, c.cui, 'ciudadano' || lpad(c.n::text, 2, '0') || '@example.com',
       '$2a$10$WlIxq5TfL1zQxHWj3iMSTOCirys.rJF87KTIM5uK.BWoXw79Qzspe', 'CIUDADANO',
       b.dia - interval '80 days'
FROM demo_base b
CROSS JOIN (VALUES
    (1, '2884964280101'),
    (2, '2923435510102'),
    (3, '3577446420102'),
    (4, '3615917650103'),
    (5, '3000377970104'),
    (6, '3038849200105'),
    (7, '3692860110105'),
    (8, '3077320430106'),
    (9, '3769802570107'),
    (10, '3808273800108'),
    (11, '3192734120109'),
    (12, '3846745030109'),
    (13, '3231205350110'),
    (14, '3885216260110'),
    (15, '3269676580111'),
    (16, '3308147810112'),
    (17, '3962158720112'),
    (18, '4000629950113'),
    (19, '4039101180114'),
    (20, '3423561500115'),
    (21, '4077572410115'),
    (22, '3462032730116'),
    (23, '4116043640116'),
    (24, '3500503960117'),
    (25, '4154514870117'),
    (26, '0010014620901'),
    (27, '2456789010901'),
    (28, '2500251980901'),
    (29, '0010021930902'),
    (30, '2538723210902'),
    (31, '0010036550904'),
    (32, '2615665670904'),
    (33, '2654136900905'),
    (34, '2692608130906'),
    (35, '0100155920907'),
    (36, '2731079360907'),
    (37, '2769550590908'),
    (38, '0100194900909'),
    (39, '2808021820909'),
    (40, '0100214390910'),
    (41, '0100233880911'),
    (42, '0100253370912'),
    (43, '0100292350914'),
    (44, '2115539680915'),
    (45, '2154010910916'),
    (46, '2192482140917'),
    (47, '2269424600919'),
    (48, '2346367060921'),
    (49, '2384838290922'),
    (50, '2461780750924')
) AS c (n, cui);

ALTER TABLE users.app_user ALTER COLUMN id RESTART WITH 54;
