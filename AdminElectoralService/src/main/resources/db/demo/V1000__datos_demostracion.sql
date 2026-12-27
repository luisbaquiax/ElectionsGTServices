-- Datos ficticios: elección, centros, mesas, partidos, candidaturas, archivos y reservas.
-- Solo se carga con el perfil "demo-datos". Los ids son fijos y coinciden con los de los demás servicios:
-- cuenta del ciudadano n = n + 3; mesa, partido y candidatura con el mismo número en todas las bases.

-- Todas las fechas parten del mismo instante: DEMO_FECHA_BASE o el inicio del día en Guatemala.
CREATE TEMP TABLE demo_base ON COMMIT DROP AS
SELECT coalesce(nullif('${demo_fecha_base}', '')::timestamptz,
                date_trunc('day', now(), 'America/Guatemala')) AS dia;

-- ---------------------------------------------------------------------------
-- Elección ABIERTA; la jornada dura DEMO_DURACION_JORNADA desde la fecha base
-- ---------------------------------------------------------------------------
INSERT INTO adminelectoral.election
    (id, code, name, party_registration_deadline, candidacy_registration_deadline,
     voter_registration_deadline, voting_start, voting_end, status, created_at, updated_at)
OVERRIDING SYSTEM VALUE
SELECT 1, 'EG-2027', 'Elecciones Generales 2027', dia - interval '45 days', dia - interval '30 days',
       dia - interval '5 days', dia, dia + interval '${demo_duracion_jornada}', 'ABIERTA',
       dia - interval '85 days', dia
FROM demo_base;

-- ---------------------------------------------------------------------------
-- Centros y mesas: un centro por municipio con votantes
-- ---------------------------------------------------------------------------
CREATE TEMP TABLE demo_centro (n INT, municipio CHAR(4), nombre TEXT) ON COMMIT DROP;
INSERT INTO demo_centro VALUES
    (1, '0101', 'Guatemala'),
    (2, '0102', 'Santa Catarina Pinula'),
    (3, '0103', 'San José Pinula'),
    (4, '0104', 'San José del Golfo'),
    (5, '0105', 'Palencia'),
    (6, '0106', 'Chinautla'),
    (7, '0107', 'San Pedro Ayampuc'),
    (8, '0108', 'Mixco'),
    (9, '0109', 'San Pedro Sacatepéquez'),
    (10, '0110', 'San Juan Sacatepéquez'),
    (11, '0111', 'San Raymundo'),
    (12, '0112', 'Chuarrancho'),
    (13, '0113', 'Fraijanes'),
    (14, '0114', 'Amatitlán'),
    (15, '0115', 'Villa Nueva'),
    (16, '0116', 'Villa Canales'),
    (17, '0117', 'San Miguel Petapa'),
    (18, '0901', 'Quetzaltenango'),
    (19, '0902', 'Salcajá'),
    (20, '0904', 'San Carlos Sija'),
    (21, '0905', 'Sibilia'),
    (22, '0906', 'Cabricán'),
    (23, '0907', 'Cajolá'),
    (24, '0908', 'San Miguel Sigüilá'),
    (25, '0909', 'San Juan Ostuncalco'),
    (26, '0910', 'San Mateo'),
    (27, '0911', 'Concepción Chiquirichapa'),
    (28, '0912', 'San Martín Sacatepéquez'),
    (29, '0914', 'Cantel'),
    (30, '0915', 'Huitán'),
    (31, '0916', 'Zunil'),
    (32, '0917', 'Colomba'),
    (33, '0919', 'El Palmar'),
    (34, '0921', 'Génova'),
    (35, '0922', 'Flores Costa Cuca'),
    (36, '0924', 'Palestina de Los Altos');

INSERT INTO adminelectoral.polling_center
    (id, election_id, code, name, address, department_code, department_name,
     municipality_code, municipality_name, created_at)
OVERRIDING SYSTEM VALUE
SELECT c.n, 1, 'CV-' || c.municipio, 'Centro de votación ' || c.nombre, 'Parque central, ' || c.nombre,
       left(c.municipio, 2), CASE left(c.municipio, 2) WHEN '01' THEN 'Guatemala' ELSE 'Quetzaltenango' END,
       c.municipio, c.nombre, b.dia - interval '70 days'
FROM demo_centro c CROSS JOIN demo_base b;

INSERT INTO adminelectoral.polling_table (id, center_id, code, capacity)
OVERRIDING SYSTEM VALUE
SELECT m.id, m.centro, m.codigo, 5
FROM (VALUES
    (1, 1, 'M1'),
    (2, 2, 'M1'),
    (3, 2, 'M2'),
    (4, 3, 'M1'),
    (5, 4, 'M1'),
    (6, 5, 'M1'),
    (7, 5, 'M2'),
    (8, 6, 'M1'),
    (9, 7, 'M1'),
    (10, 8, 'M1'),
    (11, 9, 'M1'),
    (12, 9, 'M2'),
    (13, 10, 'M1'),
    (14, 10, 'M2'),
    (15, 11, 'M1'),
    (16, 12, 'M1'),
    (17, 12, 'M2'),
    (18, 13, 'M1'),
    (19, 14, 'M1'),
    (20, 15, 'M1'),
    (21, 15, 'M2'),
    (22, 16, 'M1'),
    (23, 16, 'M2'),
    (24, 17, 'M1'),
    (25, 17, 'M2'),
    (26, 18, 'M1'),
    (27, 18, 'M2'),
    (28, 19, 'M1'),
    (29, 19, 'M2'),
    (30, 20, 'M1'),
    (31, 20, 'M2'),
    (32, 21, 'M1'),
    (33, 22, 'M1'),
    (34, 23, 'M1'),
    (35, 23, 'M2'),
    (36, 24, 'M1'),
    (37, 25, 'M1'),
    (38, 25, 'M2'),
    (39, 26, 'M1'),
    (40, 27, 'M1'),
    (41, 28, 'M1'),
    (42, 29, 'M1'),
    (43, 30, 'M1'),
    (44, 31, 'M1'),
    (45, 32, 'M1'),
    (46, 33, 'M1'),
    (47, 34, 'M1'),
    (48, 35, 'M1'),
    (49, 36, 'M1')
) AS m (id, centro, codigo);

-- ---------------------------------------------------------------------------
-- Lugares ocupados: la reserva de cada SAGA de PadronService. La 51 se compensó.
-- ---------------------------------------------------------------------------
INSERT INTO adminelectoral.table_reservation (saga_id, election_id, table_id, status, reserved_at)
SELECT ('00000000-0000-4000-8000-' || lpad(r.n::text, 12, '0'))::uuid, 1, r.mesa, 'RESERVADA',
       b.dia - interval '20 days'
FROM demo_base b
CROSS JOIN (VALUES
    (1, 1),
    (2, 2),
    (3, 3),
    (4, 4),
    (5, 5),
    (6, 6),
    (7, 7),
    (8, 8),
    (9, 9),
    (10, 10),
    (11, 11),
    (12, 12),
    (13, 13),
    (14, 14),
    (15, 15),
    (16, 16),
    (17, 17),
    (18, 18),
    (19, 19),
    (20, 20),
    (21, 21),
    (22, 22),
    (23, 23),
    (24, 24),
    (25, 25),
    (26, 26),
    (27, 27),
    (28, 26),
    (29, 28),
    (30, 29),
    (31, 30),
    (32, 31),
    (33, 32),
    (34, 33),
    (35, 34),
    (36, 35),
    (37, 36),
    (38, 37),
    (39, 38),
    (40, 39),
    (41, 40),
    (42, 41),
    (43, 42),
    (44, 43),
    (45, 44),
    (46, 45),
    (47, 46),
    (48, 47),
    (49, 48),
    (50, 49)
) AS r (n, mesa);

INSERT INTO adminelectoral.table_reservation
    (saga_id, election_id, table_id, status, reserved_at, released_at)
SELECT ('00000000-0000-4000-8000-' || lpad(51::text, 12, '0'))::uuid, 1, 5, 'LIBERADA',
       dia - interval '21 days', dia - interval '21 days'
FROM demo_base;

UPDATE adminelectoral.polling_table t
SET occupied = (SELECT count(*) FROM adminelectoral.table_reservation r
                WHERE r.table_id = t.id AND r.status = 'RESERVADA');

-- ---------------------------------------------------------------------------
-- Partidos: 3 aprobados, 1 pendiente, 1 observado y 1 rechazado
-- ---------------------------------------------------------------------------
-- "cuenta" es el id del representante en Users.
CREATE TEMP TABLE demo_partido
    (n INT, nombre TEXT, siglas TEXT, telefono CHAR(8), representante CHAR(13), estado TEXT, motivo TEXT,
     cuenta BIGINT) ON COMMIT DROP;
INSERT INTO demo_partido VALUES
    (1, 'Alianza Ciudadana', 'ALCI', '55500001', '2884964280101', 'APROBADO', NULL, 4),
    (2, 'Frente Progreso Nacional', 'FPN', '55500002', '3808273800108', 'APROBADO', NULL, 13),
    (3, 'Unidad por Guatemala', 'UPG', '55500003', '4039101180114', 'APROBADO', NULL, 22),
    (4, 'Movimiento Altiplano', 'MOAL', '55500004', '2500251980901', 'PENDIENTE', NULL, 31),
    (5, 'Nueva Ruta', 'NURU', '55500005', '2769550590908', 'OBSERVADO', 'La documentación legal no incluye la firma del representante.', 40),
    (6, 'Alianza Popular', 'ALPO', '55500006', '2192482140917', 'RECHAZADO', 'La documentación no corresponde a la organización solicitante.', 49);

-- El servicio "minio-init" del Compose de demostración sube estos objetos.
INSERT INTO files.stored_file
    (id, bucket, object_key, original_name, content_type, size_bytes, visibility, uploaded_by_user_id, created_at)
OVERRIDING SYSTEM VALUE
SELECT 2 * p.n - 1 + a.orden, 'elections-gt', 'demo/partido-' || p.n || a.sufijo, a.nombre, a.tipo, a.bytes,
       CASE WHEN a.publicable AND p.estado = 'APROBADO' THEN 'PUBLIC' ELSE 'PRIVATE' END,
       p.cuenta, b.dia - interval '60 days'
FROM demo_partido p
CROSS JOIN demo_base b
CROSS JOIN (VALUES
    (0, '-logo.png',      'logo.png',      'image/png',       406, TRUE),
    (1, '-documento.pdf', 'documento.pdf', 'application/pdf', 609, FALSE)
) AS a (orden, sufijo, nombre, tipo, bytes, publicable);

INSERT INTO adminelectoral.party
    (id, election_id, name, acronym, phone, representative_cui, logo_file_id, documentation_file_id,
     status, created_at, updated_at)
OVERRIDING SYSTEM VALUE
SELECT p.n, 1, p.nombre, p.siglas, p.telefono, p.representante, 2 * p.n - 1, 2 * p.n, p.estado,
       b.dia - interval '60 days',
       b.dia - CASE WHEN p.estado = 'PENDIENTE' THEN interval '60 days' ELSE interval '50 days' END
FROM demo_partido p CROSS JOIN demo_base b;

-- ---------------------------------------------------------------------------
-- Candidaturas: 3 a presidencia, 2 a alcaldía por municipio y 3 sin aprobar
-- ---------------------------------------------------------------------------
CREATE TEMP TABLE demo_candidatura
    (n INT, partido INT, cui CHAR(13), nombre TEXT, cargo TEXT, municipio CHAR(4), estado TEXT, motivo TEXT)
    ON COMMIT DROP;
INSERT INTO demo_candidatura VALUES
    (1, 1, '4346871020201', 'Carlos Eduardo Ramos Alvarado', 'PRESIDENCIA', NULL, 'APROBADO', NULL),
    (2, 2, '4385342250202', 'Andrea Paola Cordero Lima', 'PRESIDENCIA', NULL, 'APROBADO', NULL),
    (3, 3, '4423813480203', 'Héctor Manuel García Morales', 'PRESIDENCIA', NULL, 'APROBADO', NULL),
    (4, 1, '4231457330206', 'Mónica Andrea Ruiz Figueroa', 'ALCALDIA', '0101', 'APROBADO', NULL),
    (5, 2, '4308399790208', 'Sandra Elizabeth Martínez Gómez', 'ALCALDIA', '0101', 'APROBADO', NULL),
    (6, 2, '4654640860301', 'Fernando José Arreaga Ochoa', 'ALCALDIA', '0102', 'APROBADO', NULL),
    (7, 3, '4693112090302', 'Silvia Lorena Vásquez Aguilar', 'ALCALDIA', '0102', 'APROBADO', NULL),
    (8, 3, '4500755940313', 'Sergio Estuardo Mejía Paredes', 'ALCALDIA', '0103', 'APROBADO', NULL),
    (9, 1, '4577698400315', 'José Alejandro Castillo Ortega', 'ALCALDIA', '0103', 'APROBADO', NULL),
    (10, 1, '4616169630316', 'Gabriela Beatriz Monzón Escobar', 'ALCALDIA', '0104', 'APROBADO', NULL),
    (11, 2, '4770054550404', 'Lilian Roxana Samayoa Marroquín', 'ALCALDIA', '0104', 'APROBADO', NULL),
    (12, 2, '4846997010406', 'Carmen Elena Alvarez Sandoval', 'ALCALDIA', '0105', 'APROBADO', NULL),
    (13, 3, '4885468240407', 'Óscar Daniel Cardona Orozco', 'ALCALDIA', '0105', 'APROBADO', NULL),
    (14, 3, '4923939470408', 'Evelyn Johana Rodríguez Cruz', 'ALCALDIA', '0106', 'APROBADO', NULL),
    (15, 1, '4962410700409', 'Byron Geovanny Chávez Velásquez', 'ALCALDIA', '0106', 'APROBADO', NULL),
    (16, 1, '5039353160507', 'Diego Armando Hernández Castillo', 'ALCALDIA', '0107', 'APROBADO', NULL),
    (17, 2, '5116295620509', 'Jorge Luis Herrera Molina', 'ALCALDIA', '0107', 'APROBADO', NULL),
    (18, 2, '5154766850510', 'Kenia Maribel Pérez López', 'ALCALDIA', '0108', 'APROBADO', NULL),
    (19, 3, '5193238080511', 'Julio César Mendoza Barrios', 'ALCALDIA', '0108', 'APROBADO', NULL),
    (20, 3, '5231709310512', 'María Fernanda Gutiérrez Pineda', 'ALCALDIA', '0109', 'APROBADO', NULL),
    (21, 1, '5385594230602', 'Blanca Estela Monterroso Barrios', 'ALCALDIA', '0109', 'APROBADO', NULL),
    (22, 1, '5424065460603', 'Erick Oswaldo González Reyes', 'ALCALDIA', '0110', 'APROBADO', NULL),
    (23, 2, '5462536690604', 'Sofía Isabel Romero Juárez', 'ALCALDIA', '0110', 'APROBADO', NULL),
    (24, 2, '5501007920605', 'Miguel Ángel Paz Girón', 'ALCALDIA', '0111', 'APROBADO', NULL),
    (25, 3, '5308651770614', 'Lucía Victoria Díaz Estrada', 'ALCALDIA', '0111', 'APROBADO', NULL),
    (26, 3, '5577950380710', 'Ricardo Antonio Ruiz Figueroa', 'ALCALDIA', '0112', 'APROBADO', NULL),
    (27, 1, '5654892840712', 'Marvin Rolando Martínez Gómez', 'ALCALDIA', '0112', 'APROBADO', NULL),
    (28, 1, '5693364070713', 'Valeria Alejandra Ramos Alvarado', 'ALCALDIA', '0113', 'APROBADO', NULL),
    (29, 2, '5731835300714', 'Roberto Carlos Cordero Lima', 'ALCALDIA', '0113', 'APROBADO', NULL),
    (30, 2, '5770306530715', 'Mónica Andrea García Morales', 'ALCALDIA', '0114', 'APROBADO', NULL),
    (31, 3, '5924191450802', 'Andrea Paola Castillo Ortega', 'ALCALDIA', '0114', 'APROBADO', NULL),
    (32, 3, '5962662680803', 'Héctor Manuel Monzón Escobar', 'ALCALDIA', '0115', 'APROBADO', NULL),
    (33, 1, '6001133910804', 'Claudia Marisol Arreaga Ochoa', 'ALCALDIA', '0115', 'APROBADO', NULL),
    (34, 1, '6039605140805', 'Sergio Estuardo Vásquez Aguilar', 'ALCALDIA', '0116', 'APROBADO', NULL),
    (35, 2, '5847248990808', 'Sandra Elizabeth Mejía Paredes', 'ALCALDIA', '0116', 'APROBADO', NULL),
    (36, 2, '6116547601014', 'José Alejandro Samayoa Marroquín', 'ALCALDIA', '0117', 'APROBADO', NULL),
    (37, 3, '6193490061016', 'Fernando José Alvarez Sandoval', 'ALCALDIA', '0117', 'APROBADO', NULL),
    (38, 3, '6231961291017', 'Silvia Lorena Cardona Orozco', 'ALCALDIA', '0901', 'APROBADO', NULL),
    (39, 1, '6270432521018', 'César Augusto Rodríguez Cruz', 'ALCALDIA', '0901', 'APROBADO', NULL),
    (40, 1, '6308903751019', 'Lilian Roxana Chávez Velásquez', 'ALCALDIA', '0902', 'APROBADO', NULL),
    (41, 2, '6462788671102', 'Evelyn Johana Herrera Molina', 'ALCALDIA', '0902', 'APROBADO', NULL),
    (42, 2, '6501259901103', 'Byron Geovanny Pérez López', 'ALCALDIA', '0904', 'APROBADO', NULL),
    (43, 3, '6539731131104', 'Ana Lucía Mendoza Barrios', 'ALCALDIA', '0904', 'APROBADO', NULL),
    (44, 3, '6578202361105', 'Diego Armando Gutiérrez Pineda', 'ALCALDIA', '0905', 'APROBADO', NULL),
    (45, 1, '6385846211109', 'Carmen Elena Hernández Castillo', 'ALCALDIA', '0905', 'APROBADO', NULL),
    (46, 1, '6655144821213', 'Jorge Luis Díaz Estrada', 'ALCALDIA', '0906', 'APROBADO', NULL),
    (47, 2, '6732087281215', 'Julio César Monterroso Barrios', 'ALCALDIA', '0906', 'APROBADO', NULL),
    (48, 2, '6770558511216', 'María Fernanda González Reyes', 'ALCALDIA', '0907', 'APROBADO', NULL),
    (49, 3, '6809029741217', 'Juan Pablo Romero Juárez', 'ALCALDIA', '0907', 'APROBADO', NULL),
    (50, 3, '6847500971218', 'Lucía Victoria Paz Girón', 'ALCALDIA', '0908', 'APROBADO', NULL),
    (51, 1, '6924443431308', 'Blanca Estela Ruiz Figueroa', 'ALCALDIA', '0908', 'APROBADO', NULL),
    (52, 1, '7001385891310', 'Sofía Isabel Martínez Gómez', 'ALCALDIA', '0909', 'APROBADO', NULL),
    (53, 2, '7039857121311', 'Miguel Ángel Ramos Alvarado', 'ALCALDIA', '0909', 'APROBADO', NULL),
    (54, 2, '7078328351312', 'Patricia Raquel Cordero Lima', 'ALCALDIA', '0910', 'APROBADO', NULL),
    (55, 3, '7116799581313', 'Ricardo Antonio García Morales', 'ALCALDIA', '0910', 'APROBADO', NULL),
    (56, 3, '7232213271401', 'Valeria Alejandra Enríquez Soto', 'ALCALDIA', '0911', 'APROBADO', NULL),
    (57, 1, '7270684501402', 'Roberto Carlos Castillo Ortega', 'ALCALDIA', '0911', 'APROBADO', NULL),
    (58, 1, '7309155731403', 'Mónica Andrea Monzón Escobar', 'ALCALDIA', '0912', 'APROBADO', NULL),
    (59, 2, '7347626961404', 'Marco Vinicio Arreaga Ochoa', 'ALCALDIA', '0912', 'APROBADO', NULL),
    (60, 2, '7463040651502', 'Andrea Paola Samayoa Marroquín', 'ALCALDIA', '0914', 'APROBADO', NULL),
    (61, 3, '7501511881503', 'Héctor Manuel Sánchez Méndez', 'ALCALDIA', '0914', 'APROBADO', NULL),
    (62, 3, '7539983111504', 'Claudia Marisol Alvarez Sandoval', 'ALCALDIA', '0915', 'APROBADO', NULL),
    (63, 1, '7578454341505', 'Sergio Estuardo Cardona Orozco', 'ALCALDIA', '0915', 'APROBADO', NULL),
    (64, 1, '7386098191508', 'Sandra Elizabeth Vásquez Aguilar', 'ALCALDIA', '0916', 'APROBADO', NULL),
    (65, 2, '7616925571605', 'Rosa María Rodríguez Cruz', 'ALCALDIA', '0916', 'APROBADO', NULL),
    (66, 2, '7732339261608', 'Fernando José Hernández Castillo', 'ALCALDIA', '0917', 'APROBADO', NULL),
    (67, 3, '7770810491609', 'Silvia Lorena Jiménez Cabrera', 'ALCALDIA', '0917', 'APROBADO', NULL),
    (68, 3, '7809281721610', 'César Augusto Herrera Molina', 'ALCALDIA', '0919', 'APROBADO', NULL),
    (69, 1, '8040109101701', 'Byron Geovanny De León Rodas', 'ALCALDIA', '0919', 'APROBADO', NULL),
    (70, 1, '7847752951710', 'Lilian Roxana Pérez López', 'ALCALDIA', '0921', 'APROBADO', NULL),
    (71, 2, '7924695411712', 'Carmen Elena Gutiérrez Pineda', 'ALCALDIA', '0921', 'APROBADO', NULL),
    (72, 2, '8001637871714', 'Evelyn Johana Díaz Estrada', 'ALCALDIA', '0922', 'APROBADO', NULL),
    (73, 3, '8155522791802', 'Daniela Sofía Romero Juárez', 'ALCALDIA', '0922', 'APROBADO', NULL),
    (74, 3, '8193994021803', 'Jorge Luis Paz Girón', 'ALCALDIA', '0924', 'APROBADO', NULL),
    (75, 1, '8078580331805', 'Ana Lucía Monterroso Barrios', 'ALCALDIA', '0924', 'APROBADO', NULL),
    (76, 3, '8270936481805', 'Julio César Ruiz Figueroa', 'ALCALDIA', '0101', 'PENDIENTE', NULL),
    (77, 1, '8386350171902', 'Lucía Victoria Ramos Alvarado', 'ALCALDIA', '0102', 'OBSERVADO', 'La fotografía no permite identificar a la persona.'),
    (78, 2, '8424821401903', 'Edgar Mauricio Cordero Lima', 'ALCALDIA', '0103', 'RECHAZADO', 'El documento legal corresponde a otra persona.');

INSERT INTO files.stored_file
    (id, bucket, object_key, original_name, content_type, size_bytes, visibility, uploaded_by_user_id, created_at)
OVERRIDING SYSTEM VALUE
SELECT 12 + 2 * c.n - 1 + a.orden, 'elections-gt', 'demo/candidatura-' || c.n || a.sufijo, a.nombre, a.tipo,
       a.bytes, CASE WHEN a.publicable AND c.estado = 'APROBADO' THEN 'PUBLIC' ELSE 'PRIVATE' END,
       p.cuenta, b.dia - interval '40 days'
FROM demo_candidatura c
JOIN demo_partido p ON p.n = c.partido
CROSS JOIN demo_base b
CROSS JOIN (VALUES
    (0, '-foto.png',      'foto.png',      'image/png',       401, TRUE),
    (1, '-documento.pdf', 'documento.pdf', 'application/pdf', 609, FALSE)
) AS a (orden, sufijo, nombre, tipo, bytes, publicable);

INSERT INTO adminelectoral.candidacy
    (id, election_id, party_id, citizen_cui, candidate_name, position, municipality_code, photo_file_id,
     legal_document_file_id, status, created_at, updated_at)
OVERRIDING SYSTEM VALUE
SELECT c.n, 1, c.partido, c.cui, c.nombre, c.cargo, c.municipio, 12 + 2 * c.n - 1, 12 + 2 * c.n, c.estado,
       b.dia - interval '40 days',
       b.dia - CASE WHEN c.estado = 'PENDIENTE' THEN interval '40 days' ELSE interval '35 days' END
FROM demo_candidatura c CROSS JOIN demo_base b;

-- ---------------------------------------------------------------------------
-- Historial de revisiones: revisor1 (cuenta 2) resolvió los partidos y revisor2 (cuenta 3) las candidaturas
-- ---------------------------------------------------------------------------
INSERT INTO adminelectoral.review_history (party_id, new_status, actor_user_id, acted_at)
SELECT p.n, 'PENDIENTE', p.cuenta, b.dia - interval '60 days'
FROM demo_partido p CROSS JOIN demo_base b;

INSERT INTO adminelectoral.review_history (candidacy_id, new_status, actor_user_id, acted_at)
SELECT c.n, 'PENDIENTE', p.cuenta, b.dia - interval '40 days'
FROM demo_candidatura c JOIN demo_partido p ON p.n = c.partido CROSS JOIN demo_base b;

-- El tercer partido aprobado muestra el ciclo completo: observado, corregido y aprobado.
INSERT INTO adminelectoral.review_history
    (party_id, previous_status, new_status, reason, actor_user_id, acted_at)
SELECT 3, 'PENDIENTE', 'OBSERVADO', 'El logotipo enviado no es legible.', 2, dia - interval '57 days'
FROM demo_base;

INSERT INTO adminelectoral.review_history (party_id, previous_status, new_status, actor_user_id, acted_at)
SELECT p.n, 'OBSERVADO', 'PENDIENTE', p.cuenta, b.dia - interval '54 days'
FROM demo_partido p CROSS JOIN demo_base b
WHERE p.n = 3;

INSERT INTO adminelectoral.review_history
    (party_id, previous_status, new_status, reason, actor_user_id, acted_at)
SELECT p.n, 'PENDIENTE', p.estado, p.motivo, 2, b.dia - interval '50 days'
FROM demo_partido p CROSS JOIN demo_base b
WHERE p.estado <> 'PENDIENTE';

INSERT INTO adminelectoral.review_history
    (candidacy_id, previous_status, new_status, reason, actor_user_id, acted_at)
SELECT c.n, 'PENDIENTE', c.estado, c.motivo, 3, b.dia - interval '35 days'
FROM demo_candidatura c CROSS JOIN demo_base b
WHERE c.estado <> 'PENDIENTE';

-- ---------------------------------------------------------------------------
-- Los ids siguientes continúan después de los fijos
-- ---------------------------------------------------------------------------
ALTER TABLE adminelectoral.election       ALTER COLUMN id RESTART WITH 2;
ALTER TABLE adminelectoral.polling_center ALTER COLUMN id RESTART WITH 37;
ALTER TABLE adminelectoral.polling_table  ALTER COLUMN id RESTART WITH 50;
ALTER TABLE adminelectoral.party          ALTER COLUMN id RESTART WITH 7;
ALTER TABLE adminelectoral.candidacy      ALTER COLUMN id RESTART WITH 79;
ALTER TABLE files.stored_file             ALTER COLUMN id RESTART WITH 169;
