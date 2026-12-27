-- Datos ficticios: 50 empadronados, cada uno con su SAGA, y dos SAGA sin completar.
-- Solo se carga con el perfil "demo-datos". Los ids son fijos y coinciden con los de los demás servicios:
-- cuenta del ciudadano n = n + 3; mesa, partido y candidatura con el mismo número en todas las bases.
-- La mesa de cada quien es la que reservó su SAGA en AdminElectoralService.

-- Todas las fechas parten del mismo instante: DEMO_FECHA_BASE o el inicio del día en Guatemala.
CREATE TEMP TABLE demo_base ON COMMIT DROP AS
SELECT coalesce(nullif('${demo_fecha_base}', '')::timestamptz,
                date_trunc('day', now(), 'America/Guatemala')) AS dia;

INSERT INTO padron.election_ref
    (election_id, code, name, voter_registration_deadline, voting_start, received_at)
SELECT 1, 'EG-2027', 'Elecciones Generales 2027', dia - interval '5 days', dia, dia - interval '30 days'
FROM demo_base;

CREATE TEMP TABLE demo_empadronado
    (n INT, cui CHAR(13), municipio CHAR(4), nombre_municipio TEXT, mesa BIGINT, codigo_mesa TEXT)
    ON COMMIT DROP;
INSERT INTO demo_empadronado VALUES
    (1, '2884964280101', '0101', 'Guatemala', 1, 'M1'),
    (2, '2923435510102', '0102', 'Santa Catarina Pinula', 2, 'M1'),
    (3, '3577446420102', '0102', 'Santa Catarina Pinula', 3, 'M2'),
    (4, '3615917650103', '0103', 'San José Pinula', 4, 'M1'),
    (5, '3000377970104', '0104', 'San José del Golfo', 5, 'M1'),
    (6, '3038849200105', '0105', 'Palencia', 6, 'M1'),
    (7, '3692860110105', '0105', 'Palencia', 7, 'M2'),
    (8, '3077320430106', '0106', 'Chinautla', 8, 'M1'),
    (9, '3769802570107', '0107', 'San Pedro Ayampuc', 9, 'M1'),
    (10, '3808273800108', '0108', 'Mixco', 10, 'M1'),
    (11, '3192734120109', '0109', 'San Pedro Sacatepéquez', 11, 'M1'),
    (12, '3846745030109', '0109', 'San Pedro Sacatepéquez', 12, 'M2'),
    (13, '3231205350110', '0110', 'San Juan Sacatepéquez', 13, 'M1'),
    (14, '3885216260110', '0110', 'San Juan Sacatepéquez', 14, 'M2'),
    (15, '3269676580111', '0111', 'San Raymundo', 15, 'M1'),
    (16, '3308147810112', '0112', 'Chuarrancho', 16, 'M1'),
    (17, '3962158720112', '0112', 'Chuarrancho', 17, 'M2'),
    (18, '4000629950113', '0113', 'Fraijanes', 18, 'M1'),
    (19, '4039101180114', '0114', 'Amatitlán', 19, 'M1'),
    (20, '3423561500115', '0115', 'Villa Nueva', 20, 'M1'),
    (21, '4077572410115', '0115', 'Villa Nueva', 21, 'M2'),
    (22, '3462032730116', '0116', 'Villa Canales', 22, 'M1'),
    (23, '4116043640116', '0116', 'Villa Canales', 23, 'M2'),
    (24, '3500503960117', '0117', 'San Miguel Petapa', 24, 'M1'),
    (25, '4154514870117', '0117', 'San Miguel Petapa', 25, 'M2'),
    (26, '0010014620901', '0901', 'Quetzaltenango', 26, 'M1'),
    (27, '2456789010901', '0901', 'Quetzaltenango', 27, 'M2'),
    (28, '2500251980901', '0901', 'Quetzaltenango', 26, 'M1'),
    (29, '0010021930902', '0902', 'Salcajá', 28, 'M1'),
    (30, '2538723210902', '0902', 'Salcajá', 29, 'M2'),
    (31, '0010036550904', '0904', 'San Carlos Sija', 30, 'M1'),
    (32, '2615665670904', '0904', 'San Carlos Sija', 31, 'M2'),
    (33, '2654136900905', '0905', 'Sibilia', 32, 'M1'),
    (34, '2692608130906', '0906', 'Cabricán', 33, 'M1'),
    (35, '0100155920907', '0907', 'Cajolá', 34, 'M1'),
    (36, '2731079360907', '0907', 'Cajolá', 35, 'M2'),
    (37, '2769550590908', '0908', 'San Miguel Sigüilá', 36, 'M1'),
    (38, '0100194900909', '0909', 'San Juan Ostuncalco', 37, 'M1'),
    (39, '2808021820909', '0909', 'San Juan Ostuncalco', 38, 'M2'),
    (40, '0100214390910', '0910', 'San Mateo', 39, 'M1'),
    (41, '0100233880911', '0911', 'Concepción Chiquirichapa', 40, 'M1'),
    (42, '0100253370912', '0912', 'San Martín Sacatepéquez', 41, 'M1'),
    (43, '0100292350914', '0914', 'Cantel', 42, 'M1'),
    (44, '2115539680915', '0915', 'Huitán', 43, 'M1'),
    (45, '2154010910916', '0916', 'Zunil', 44, 'M1'),
    (46, '2192482140917', '0917', 'Colomba', 45, 'M1'),
    (47, '2269424600919', '0919', 'El Palmar', 46, 'M1'),
    (48, '2346367060921', '0921', 'Génova', 47, 'M1'),
    (49, '2384838290922', '0922', 'Flores Costa Cuca', 48, 'M1'),
    (50, '2461780750924', '0924', 'Palestina de Los Altos', 49, 'M1');

-- ---------------------------------------------------------------------------
-- SAGA completadas: una por empadronado
-- ---------------------------------------------------------------------------
INSERT INTO padron.registration_saga
    (id, election_id, citizen_cui, status, current_step, table_id, started_at, updated_at, finished_at)
SELECT ('00000000-0000-4000-8000-' || lpad(e.n::text, 12, '0'))::uuid, 1, e.cui, 'COMPLETADA', 'CONFIRMAR', e.mesa,
       b.dia - interval '20 days', b.dia - interval '20 days', b.dia - interval '20 days'
FROM demo_empadronado e CROSS JOIN demo_base b;

INSERT INTO padron.registration_saga_step (saga_id, step, outcome, occurred_at)
SELECT ('00000000-0000-4000-8000-' || lpad(e.n::text, 12, '0'))::uuid, p.paso, 'EXITOSO', b.dia - interval '20 days'
FROM demo_empadronado e
CROSS JOIN demo_base b
CROSS JOIN (VALUES (1, 'VALIDAR_SOLICITUD'), (2, 'VALIDAR_RENAP'), (3, 'RESERVAR_LUGAR'),
                   (4, 'REGISTRAR_PADRON'), (5, 'CONFIRMAR')) AS p (orden, paso)
ORDER BY e.n, p.orden;

INSERT INTO padron.voter_registration
    (saga_id, election_id, citizen_cui, table_id, table_code, center_code, center_name, center_address,
     department_code, municipality_code, enabled, verified_at, registered_at)
SELECT ('00000000-0000-4000-8000-' || lpad(e.n::text, 12, '0'))::uuid, 1, e.cui, e.mesa, e.codigo_mesa,
       'CV-' || e.municipio, 'Centro de votación ' || e.nombre_municipio,
       'Parque central, ' || e.nombre_municipio, left(e.municipio, 2), e.municipio, TRUE,
       b.dia - interval '20 days', b.dia - interval '20 days'
FROM demo_empadronado e CROSS JOIN demo_base b
ORDER BY e.n;

-- ---------------------------------------------------------------------------
-- Dos intentos anteriores sin completar; ambos ciudadanos se empadronaron al día siguiente.
--   51 COMPENSADA: falló el registro en el padrón y se liberó el lugar reservado
--   52 FALLIDA:    RENAP no respondió; no había nada que compensar
-- ---------------------------------------------------------------------------
INSERT INTO padron.registration_saga
    (id, election_id, citizen_cui, status, current_step, table_id, failure_code, failure_reason,
     started_at, updated_at, finished_at)
SELECT ('00000000-0000-4000-8000-' || lpad(s.saga::text, 12, '0'))::uuid, 1, e.cui, s.estado, s.paso,
       CASE WHEN s.estado = 'COMPENSADA' THEN e.mesa END, s.codigo, s.motivo,
       b.dia - interval '21 days', b.dia - interval '21 days', b.dia - interval '21 days'
FROM (VALUES
    (51, 5, 'COMPENSADA', 'LIBERAR_LUGAR', 'error-interno', 'No se pudo guardar el empadronamiento.'),
    (52, 9, 'FALLIDA', 'VALIDAR_RENAP', 'renap-no-disponible', 'RENAP no está disponible.')
) AS s (saga, n, estado, paso, codigo, motivo)
JOIN demo_empadronado e ON e.n = s.n
CROSS JOIN demo_base b;

INSERT INTO padron.registration_saga_step (saga_id, step, outcome, detail, occurred_at)
SELECT ('00000000-0000-4000-8000-' || lpad(p.saga::text, 12, '0'))::uuid, p.paso, p.resultado, p.detalle,
       b.dia - interval '21 days'
FROM (VALUES
    (1, 51, 'VALIDAR_SOLICITUD', 'EXITOSO', NULL),
    (2, 51, 'VALIDAR_RENAP',     'EXITOSO', NULL),
    (3, 51, 'RESERVAR_LUGAR',    'EXITOSO', NULL),
    (4, 51, 'REGISTRAR_PADRON',  'FALLIDO', 'error-interno'),
    (5, 51, 'LIBERAR_LUGAR',     'EXITOSO', NULL),
    (6, 52, 'VALIDAR_SOLICITUD', 'EXITOSO', NULL),
    (7, 52, 'VALIDAR_RENAP',     'FALLIDO', 'renap-no-disponible')
) AS p (orden, saga, paso, resultado, detalle)
CROSS JOIN demo_base b
ORDER BY p.orden;
