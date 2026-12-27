-- Datos ficticios: copias locales de la elección, 30 participaciones y 30 papeletas.
-- Solo se carga con el perfil "demo-datos". Los ids son fijos y coinciden con los de los demás servicios:
-- cuenta del ciudadano n = n + 3; mesa, partido y candidatura con el mismo número en todas las bases.
-- Quedan 20 ciudadanos sin votar para la demostración.

-- Todas las fechas parten del mismo instante: DEMO_FECHA_BASE o el inicio del día en Guatemala.
CREATE TEMP TABLE demo_base ON COMMIT DROP AS
SELECT coalesce(nullif('${demo_fecha_base}', '')::timestamptz,
                date_trunc('day', now(), 'America/Guatemala')) AS dia;

-- ---------------------------------------------------------------------------
-- Copias locales: lo que habrían traído EleccionProgramada, EleccionAbierta y EmpadronamientoConfirmado
-- ---------------------------------------------------------------------------
INSERT INTO voting.election_ref (election_id, code, name, status, voting_start, voting_end, updated_at)
SELECT 1, 'EG-2027', 'Elecciones Generales 2027', 'ABIERTA', dia, dia + interval '${demo_duracion_jornada}', dia
FROM demo_base;

INSERT INTO voting.municipality_ref
    (election_id, municipality_code, municipality_name, department_code, department_name)
SELECT 1, m.codigo, m.nombre, left(m.codigo, 2),
       CASE left(m.codigo, 2) WHEN '01' THEN 'Guatemala' ELSE 'Quetzaltenango' END
FROM (VALUES
    ('0101', 'Guatemala'),
    ('0102', 'Santa Catarina Pinula'),
    ('0103', 'San José Pinula'),
    ('0104', 'San José del Golfo'),
    ('0105', 'Palencia'),
    ('0106', 'Chinautla'),
    ('0107', 'San Pedro Ayampuc'),
    ('0108', 'Mixco'),
    ('0109', 'San Pedro Sacatepéquez'),
    ('0110', 'San Juan Sacatepéquez'),
    ('0111', 'San Raymundo'),
    ('0112', 'Chuarrancho'),
    ('0113', 'Fraijanes'),
    ('0114', 'Amatitlán'),
    ('0115', 'Villa Nueva'),
    ('0116', 'Villa Canales'),
    ('0117', 'San Miguel Petapa'),
    ('0901', 'Quetzaltenango'),
    ('0902', 'Salcajá'),
    ('0904', 'San Carlos Sija'),
    ('0905', 'Sibilia'),
    ('0906', 'Cabricán'),
    ('0907', 'Cajolá'),
    ('0908', 'San Miguel Sigüilá'),
    ('0909', 'San Juan Ostuncalco'),
    ('0910', 'San Mateo'),
    ('0911', 'Concepción Chiquirichapa'),
    ('0912', 'San Martín Sacatepéquez'),
    ('0914', 'Cantel'),
    ('0915', 'Huitán'),
    ('0916', 'Zunil'),
    ('0917', 'Colomba'),
    ('0919', 'El Palmar'),
    ('0921', 'Génova'),
    ('0922', 'Flores Costa Cuca'),
    ('0924', 'Palestina de Los Altos')
) AS m (codigo, nombre);

INSERT INTO voting.candidacy_ref
    (candidacy_id, election_id, position, municipality_code, candidate_name, party_name, party_acronym,
     photo_file_id)
SELECT c.id, 1, c.cargo, c.municipio, c.nombre, p.nombre, p.siglas, 12 + 2 * c.id - 1
FROM (VALUES
    (1, 1, 'Carlos Eduardo Ramos Alvarado', 'PRESIDENCIA', NULL),
    (2, 2, 'Andrea Paola Cordero Lima', 'PRESIDENCIA', NULL),
    (3, 3, 'Héctor Manuel García Morales', 'PRESIDENCIA', NULL),
    (4, 1, 'Mónica Andrea Ruiz Figueroa', 'ALCALDIA', '0101'),
    (5, 2, 'Sandra Elizabeth Martínez Gómez', 'ALCALDIA', '0101'),
    (6, 2, 'Fernando José Arreaga Ochoa', 'ALCALDIA', '0102'),
    (7, 3, 'Silvia Lorena Vásquez Aguilar', 'ALCALDIA', '0102'),
    (8, 3, 'Sergio Estuardo Mejía Paredes', 'ALCALDIA', '0103'),
    (9, 1, 'José Alejandro Castillo Ortega', 'ALCALDIA', '0103'),
    (10, 1, 'Gabriela Beatriz Monzón Escobar', 'ALCALDIA', '0104'),
    (11, 2, 'Lilian Roxana Samayoa Marroquín', 'ALCALDIA', '0104'),
    (12, 2, 'Carmen Elena Alvarez Sandoval', 'ALCALDIA', '0105'),
    (13, 3, 'Óscar Daniel Cardona Orozco', 'ALCALDIA', '0105'),
    (14, 3, 'Evelyn Johana Rodríguez Cruz', 'ALCALDIA', '0106'),
    (15, 1, 'Byron Geovanny Chávez Velásquez', 'ALCALDIA', '0106'),
    (16, 1, 'Diego Armando Hernández Castillo', 'ALCALDIA', '0107'),
    (17, 2, 'Jorge Luis Herrera Molina', 'ALCALDIA', '0107'),
    (18, 2, 'Kenia Maribel Pérez López', 'ALCALDIA', '0108'),
    (19, 3, 'Julio César Mendoza Barrios', 'ALCALDIA', '0108'),
    (20, 3, 'María Fernanda Gutiérrez Pineda', 'ALCALDIA', '0109'),
    (21, 1, 'Blanca Estela Monterroso Barrios', 'ALCALDIA', '0109'),
    (22, 1, 'Erick Oswaldo González Reyes', 'ALCALDIA', '0110'),
    (23, 2, 'Sofía Isabel Romero Juárez', 'ALCALDIA', '0110'),
    (24, 2, 'Miguel Ángel Paz Girón', 'ALCALDIA', '0111'),
    (25, 3, 'Lucía Victoria Díaz Estrada', 'ALCALDIA', '0111'),
    (26, 3, 'Ricardo Antonio Ruiz Figueroa', 'ALCALDIA', '0112'),
    (27, 1, 'Marvin Rolando Martínez Gómez', 'ALCALDIA', '0112'),
    (28, 1, 'Valeria Alejandra Ramos Alvarado', 'ALCALDIA', '0113'),
    (29, 2, 'Roberto Carlos Cordero Lima', 'ALCALDIA', '0113'),
    (30, 2, 'Mónica Andrea García Morales', 'ALCALDIA', '0114'),
    (31, 3, 'Andrea Paola Castillo Ortega', 'ALCALDIA', '0114'),
    (32, 3, 'Héctor Manuel Monzón Escobar', 'ALCALDIA', '0115'),
    (33, 1, 'Claudia Marisol Arreaga Ochoa', 'ALCALDIA', '0115'),
    (34, 1, 'Sergio Estuardo Vásquez Aguilar', 'ALCALDIA', '0116'),
    (35, 2, 'Sandra Elizabeth Mejía Paredes', 'ALCALDIA', '0116'),
    (36, 2, 'José Alejandro Samayoa Marroquín', 'ALCALDIA', '0117'),
    (37, 3, 'Fernando José Alvarez Sandoval', 'ALCALDIA', '0117'),
    (38, 3, 'Silvia Lorena Cardona Orozco', 'ALCALDIA', '0901'),
    (39, 1, 'César Augusto Rodríguez Cruz', 'ALCALDIA', '0901'),
    (40, 1, 'Lilian Roxana Chávez Velásquez', 'ALCALDIA', '0902'),
    (41, 2, 'Evelyn Johana Herrera Molina', 'ALCALDIA', '0902'),
    (42, 2, 'Byron Geovanny Pérez López', 'ALCALDIA', '0904'),
    (43, 3, 'Ana Lucía Mendoza Barrios', 'ALCALDIA', '0904'),
    (44, 3, 'Diego Armando Gutiérrez Pineda', 'ALCALDIA', '0905'),
    (45, 1, 'Carmen Elena Hernández Castillo', 'ALCALDIA', '0905'),
    (46, 1, 'Jorge Luis Díaz Estrada', 'ALCALDIA', '0906'),
    (47, 2, 'Julio César Monterroso Barrios', 'ALCALDIA', '0906'),
    (48, 2, 'María Fernanda González Reyes', 'ALCALDIA', '0907'),
    (49, 3, 'Juan Pablo Romero Juárez', 'ALCALDIA', '0907'),
    (50, 3, 'Lucía Victoria Paz Girón', 'ALCALDIA', '0908'),
    (51, 1, 'Blanca Estela Ruiz Figueroa', 'ALCALDIA', '0908'),
    (52, 1, 'Sofía Isabel Martínez Gómez', 'ALCALDIA', '0909'),
    (53, 2, 'Miguel Ángel Ramos Alvarado', 'ALCALDIA', '0909'),
    (54, 2, 'Patricia Raquel Cordero Lima', 'ALCALDIA', '0910'),
    (55, 3, 'Ricardo Antonio García Morales', 'ALCALDIA', '0910'),
    (56, 3, 'Valeria Alejandra Enríquez Soto', 'ALCALDIA', '0911'),
    (57, 1, 'Roberto Carlos Castillo Ortega', 'ALCALDIA', '0911'),
    (58, 1, 'Mónica Andrea Monzón Escobar', 'ALCALDIA', '0912'),
    (59, 2, 'Marco Vinicio Arreaga Ochoa', 'ALCALDIA', '0912'),
    (60, 2, 'Andrea Paola Samayoa Marroquín', 'ALCALDIA', '0914'),
    (61, 3, 'Héctor Manuel Sánchez Méndez', 'ALCALDIA', '0914'),
    (62, 3, 'Claudia Marisol Alvarez Sandoval', 'ALCALDIA', '0915'),
    (63, 1, 'Sergio Estuardo Cardona Orozco', 'ALCALDIA', '0915'),
    (64, 1, 'Sandra Elizabeth Vásquez Aguilar', 'ALCALDIA', '0916'),
    (65, 2, 'Rosa María Rodríguez Cruz', 'ALCALDIA', '0916'),
    (66, 2, 'Fernando José Hernández Castillo', 'ALCALDIA', '0917'),
    (67, 3, 'Silvia Lorena Jiménez Cabrera', 'ALCALDIA', '0917'),
    (68, 3, 'César Augusto Herrera Molina', 'ALCALDIA', '0919'),
    (69, 1, 'Byron Geovanny De León Rodas', 'ALCALDIA', '0919'),
    (70, 1, 'Lilian Roxana Pérez López', 'ALCALDIA', '0921'),
    (71, 2, 'Carmen Elena Gutiérrez Pineda', 'ALCALDIA', '0921'),
    (72, 2, 'Evelyn Johana Díaz Estrada', 'ALCALDIA', '0922'),
    (73, 3, 'Daniela Sofía Romero Juárez', 'ALCALDIA', '0922'),
    (74, 3, 'Jorge Luis Paz Girón', 'ALCALDIA', '0924'),
    (75, 1, 'Ana Lucía Monterroso Barrios', 'ALCALDIA', '0924')
) AS c (id, partido, nombre, cargo, municipio)
JOIN (VALUES
    (1, 'Alianza Ciudadana', 'ALCI'),
    (2, 'Frente Progreso Nacional', 'FPN'),
    (3, 'Unidad por Guatemala', 'UPG')
) AS p (n, nombre, siglas) ON p.n = c.partido;

INSERT INTO voting.voter_ref (election_id, citizen_cui, table_id, municipality_code, received_at)
SELECT 1, e.cui, e.mesa, e.municipio, b.dia - interval '20 days'
FROM demo_base b
CROSS JOIN (VALUES
    ('2884964280101', 1, '0101'),
    ('2923435510102', 2, '0102'),
    ('3577446420102', 3, '0102'),
    ('3615917650103', 4, '0103'),
    ('3000377970104', 5, '0104'),
    ('3038849200105', 6, '0105'),
    ('3692860110105', 7, '0105'),
    ('3077320430106', 8, '0106'),
    ('3769802570107', 9, '0107'),
    ('3808273800108', 10, '0108'),
    ('3192734120109', 11, '0109'),
    ('3846745030109', 12, '0109'),
    ('3231205350110', 13, '0110'),
    ('3885216260110', 14, '0110'),
    ('3269676580111', 15, '0111'),
    ('3308147810112', 16, '0112'),
    ('3962158720112', 17, '0112'),
    ('4000629950113', 18, '0113'),
    ('4039101180114', 19, '0114'),
    ('3423561500115', 20, '0115'),
    ('4077572410115', 21, '0115'),
    ('3462032730116', 22, '0116'),
    ('4116043640116', 23, '0116'),
    ('3500503960117', 24, '0117'),
    ('4154514870117', 25, '0117'),
    ('0010014620901', 26, '0901'),
    ('2456789010901', 27, '0901'),
    ('2500251980901', 26, '0901'),
    ('0010021930902', 28, '0902'),
    ('2538723210902', 29, '0902'),
    ('0010036550904', 30, '0904'),
    ('2615665670904', 31, '0904'),
    ('2654136900905', 32, '0905'),
    ('2692608130906', 33, '0906'),
    ('0100155920907', 34, '0907'),
    ('2731079360907', 35, '0907'),
    ('2769550590908', 36, '0908'),
    ('0100194900909', 37, '0909'),
    ('2808021820909', 38, '0909'),
    ('0100214390910', 39, '0910'),
    ('0100233880911', 40, '0911'),
    ('0100253370912', 41, '0912'),
    ('0100292350914', 42, '0914'),
    ('2115539680915', 43, '0915'),
    ('2154010910916', 44, '0916'),
    ('2192482140917', 45, '0917'),
    ('2269424600919', 46, '0919'),
    ('2346367060921', 47, '0921'),
    ('2384838290922', 48, '0922'),
    ('2461780750924', 49, '0924')
) AS e (cui, mesa, municipio);

-- ---------------------------------------------------------------------------
-- Participación: quiénes votaron
-- ---------------------------------------------------------------------------
INSERT INTO voting.participation (election_id, citizen_cui, table_id, voted_at)
SELECT 1, v.citizen_cui, v.table_id, b.dia
FROM voting.voter_ref v CROSS JOIN demo_base b
WHERE v.citizen_cui IN (
    '2884964280101',
    '2923435510102',
    '3577446420102',
    '3038849200105',
    '3692860110105',
    '3077320430106',
    '3192734120109',
    '3846745030109',
    '3231205350110',
    '3308147810112',
    '3962158720112',
    '4000629950113',
    '4077572410115',
    '3462032730116',
    '4116043640116',
    '0010014620901',
    '2456789010901',
    '2500251980901',
    '0010036550904',
    '2615665670904',
    '2654136900905',
    '2731079360907',
    '2769550590908',
    '0100194900909',
    '0100233880911',
    '0100253370912',
    '0100292350914',
    '2192482140917',
    '2269424600919',
    '2346367060921');

-- ---------------------------------------------------------------------------
-- Papeletas: parten solo del número de votos por municipio, nunca de quién los emitió
-- ---------------------------------------------------------------------------
CREATE TEMP TABLE demo_papeleta ON COMMIT DROP AS
SELECT gen_random_uuid() AS id, m.municipio,
       row_number() OVER (ORDER BY m.municipio, voto) AS n
FROM (VALUES
    ('0101', 1),
    ('0102', 2),
    ('0105', 2),
    ('0106', 1),
    ('0109', 2),
    ('0110', 1),
    ('0112', 2),
    ('0113', 1),
    ('0115', 1),
    ('0116', 2),
    ('0901', 3),
    ('0904', 2),
    ('0905', 1),
    ('0907', 1),
    ('0908', 1),
    ('0909', 1),
    ('0911', 1),
    ('0912', 1),
    ('0914', 1),
    ('0917', 1),
    ('0919', 1),
    ('0921', 1)
) AS m (municipio, votos)
CROSS JOIN LATERAL generate_series(1, m.votos) AS voto;

INSERT INTO voting.ballot (id, election_id, municipality_code)
SELECT id, 1, municipio FROM demo_papeleta ORDER BY id;

-- Reparto fijo: cada décima papeleta es voto en blanco en ambos cargos.
INSERT INTO voting.ballot_selection (ballot_id, position, candidacy_id, is_blank)
SELECT p.id, cargo.nombre, elegida.id, elegida.id IS NULL
FROM demo_papeleta p
CROSS JOIN (VALUES ('PRESIDENCIA'), ('ALCALDIA')) AS cargo (nombre)
LEFT JOIN LATERAL (
    SELECT o.id
    FROM (SELECT c.candidacy_id AS id, row_number() OVER (ORDER BY c.candidacy_id) - 1 AS orden,
                 count(*) OVER () AS total
          FROM voting.candidacy_ref c
          WHERE c.position = cargo.nombre
            AND (c.municipality_code IS NULL OR c.municipality_code = p.municipio)) o
    WHERE p.n % 10 <> 0 AND o.orden = (p.n * p.n + p.n / 4) % o.total
) elegida ON TRUE
ORDER BY p.id;
