-- Datos ficticios de demostración. Solo se cargan con el perfil "demo".
-- Los CUI existen en el RENAP simulado: son adultos habilitados y cada uno vota en su municipio
-- de residencia. Las fechas son relativas al momento de la carga, para que la elección quede ABIERTA.
--
-- Contraseñas: admin -> admin-demo-2027; revisor1 y revisor2 -> revisor-demo-2027;
--              ciudadanos -> ciudadano-demo-2027 (su usuario es el CUI).

-- ---------------------------------------------------------------------------
-- Cuentas: 1 administrador, 2 revisores y 50 ciudadanos
-- ---------------------------------------------------------------------------
INSERT INTO users.app_user (username, email, password_hash, role, created_at) VALUES
    ('admin',    'admin@example.com',    '$2a$10$UUWwhLKZjWxgpJgV3phBq.saP6n2gRiEOr6y0qqXjrDLWb/A3DS7y', 'ADMINISTRADOR_ELECTORAL', now() - interval '90 days'),
    ('revisor1', 'revisor1@example.com', '$2a$10$DNqsy1Nxi8PAH42osR5jYOSG4Ea3cdggc8q64CQDwf4ULlgCT2QkO', 'REVISOR_ELECTORAL',       now() - interval '90 days'),
    ('revisor2', 'revisor2@example.com', '$2a$10$DNqsy1Nxi8PAH42osR5jYOSG4Ea3cdggc8q64CQDwf4ULlgCT2QkO', 'REVISOR_ELECTORAL',       now() - interval '90 days');

CREATE TEMP TABLE demo_ciudadano (n INT, cui CHAR(13), municipio CHAR(4), ya_voto BOOLEAN) ON COMMIT DROP;
INSERT INTO demo_ciudadano VALUES
    (1, '2884964280101', '0101', TRUE),
    (2, '2923435510102', '0102', TRUE),
    (3, '3577446420102', '0102', TRUE),
    (4, '3615917650103', '0103', FALSE),
    (5, '3000377970104', '0104', FALSE),
    (6, '3038849200105', '0105', TRUE),
    (7, '3692860110105', '0105', TRUE),
    (8, '3077320430106', '0106', TRUE),
    (9, '3769802570107', '0107', FALSE),
    (10, '3808273800108', '0108', FALSE),
    (11, '3192734120109', '0109', TRUE),
    (12, '3846745030109', '0109', TRUE),
    (13, '3231205350110', '0110', TRUE),
    (14, '3885216260110', '0110', FALSE),
    (15, '3269676580111', '0111', FALSE),
    (16, '3308147810112', '0112', TRUE),
    (17, '3962158720112', '0112', TRUE),
    (18, '4000629950113', '0113', TRUE),
    (19, '4039101180114', '0114', FALSE),
    (20, '3423561500115', '0115', FALSE),
    (21, '4077572410115', '0115', TRUE),
    (22, '3462032730116', '0116', TRUE),
    (23, '4116043640116', '0116', TRUE),
    (24, '3500503960117', '0117', FALSE),
    (25, '4154514870117', '0117', FALSE),
    (26, '0010014620901', '0901', TRUE),
    (27, '2456789010901', '0901', TRUE),
    (28, '2500251980901', '0901', TRUE),
    (29, '0010021930902', '0902', FALSE),
    (30, '2538723210902', '0902', FALSE),
    (31, '0010036550904', '0904', TRUE),
    (32, '2615665670904', '0904', TRUE),
    (33, '2654136900905', '0905', TRUE),
    (34, '2692608130906', '0906', FALSE),
    (35, '0100155920907', '0907', FALSE),
    (36, '2731079360907', '0907', TRUE),
    (37, '2769550590908', '0908', TRUE),
    (38, '0100194900909', '0909', TRUE),
    (39, '2808021820909', '0909', FALSE),
    (40, '0100214390910', '0910', FALSE),
    (41, '0100233880911', '0911', TRUE),
    (42, '0100253370912', '0912', TRUE),
    (43, '0100292350914', '0914', TRUE),
    (44, '2115539680915', '0915', FALSE),
    (45, '2154010910916', '0916', FALSE),
    (46, '2192482140917', '0917', TRUE),
    (47, '2269424600919', '0919', TRUE),
    (48, '2346367060921', '0921', TRUE),
    (49, '2384838290922', '0922', FALSE),
    (50, '2461780750924', '0924', FALSE);

INSERT INTO users.app_user (username, cui, email, password_hash, role, created_at)
SELECT cui, cui, 'ciudadano' || lpad(n::text, 2, '0') || '@example.com',
       '$2a$10$WlIxq5TfL1zQxHWj3iMSTOCirys.rJF87KTIM5uK.BWoXw79Qzspe', 'CIUDADANO', now() - interval '80 days'
FROM demo_ciudadano
ORDER BY n;

-- ---------------------------------------------------------------------------
-- Elección ABIERTA; la duración de la jornada se configura con DEMO_DURACION_JORNADA
-- ---------------------------------------------------------------------------
INSERT INTO adminelectoral.election
    (code, name, party_registration_deadline, candidacy_registration_deadline,
     voter_registration_deadline, voting_start, voting_end, status, created_at, updated_at)
VALUES
    ('EG-2027', 'Elecciones Generales 2027', now() - interval '45 days', now() - interval '30 days',
     now() - interval '5 days', now() - interval '1 hour',
     now() + interval '${demo_duracion_jornada}', 'ABIERTA', now() - interval '85 days', now() - interval '1 hour');

-- ---------------------------------------------------------------------------
-- Centros y mesas: un centro por municipio con votantes
-- ---------------------------------------------------------------------------
CREATE TEMP TABLE demo_centro (n INT, municipio CHAR(4), nombre TEXT, mesas INT) ON COMMIT DROP;
INSERT INTO demo_centro VALUES
    (1, '0101', 'Guatemala', 1),
    (2, '0102', 'Santa Catarina Pinula', 2),
    (3, '0103', 'San José Pinula', 1),
    (4, '0104', 'San José del Golfo', 1),
    (5, '0105', 'Palencia', 2),
    (6, '0106', 'Chinautla', 1),
    (7, '0107', 'San Pedro Ayampuc', 1),
    (8, '0108', 'Mixco', 1),
    (9, '0109', 'San Pedro Sacatepéquez', 2),
    (10, '0110', 'San Juan Sacatepéquez', 2),
    (11, '0111', 'San Raymundo', 1),
    (12, '0112', 'Chuarrancho', 2),
    (13, '0113', 'Fraijanes', 1),
    (14, '0114', 'Amatitlán', 1),
    (15, '0115', 'Villa Nueva', 2),
    (16, '0116', 'Villa Canales', 2),
    (17, '0117', 'San Miguel Petapa', 2),
    (18, '0901', 'Quetzaltenango', 2),
    (19, '0902', 'Salcajá', 2),
    (20, '0904', 'San Carlos Sija', 2),
    (21, '0905', 'Sibilia', 1),
    (22, '0906', 'Cabricán', 1),
    (23, '0907', 'Cajolá', 2),
    (24, '0908', 'San Miguel Sigüilá', 1),
    (25, '0909', 'San Juan Ostuncalco', 2),
    (26, '0910', 'San Mateo', 1),
    (27, '0911', 'Concepción Chiquirichapa', 1),
    (28, '0912', 'San Martín Sacatepéquez', 1),
    (29, '0914', 'Cantel', 1),
    (30, '0915', 'Huitán', 1),
    (31, '0916', 'Zunil', 1),
    (32, '0917', 'Colomba', 1),
    (33, '0919', 'El Palmar', 1),
    (34, '0921', 'Génova', 1),
    (35, '0922', 'Flores Costa Cuca', 1),
    (36, '0924', 'Palestina de Los Altos', 1);

INSERT INTO adminelectoral.polling_center
    (election_id, code, name, address, department_code, municipality_code, created_at)
SELECT e.id, 'CV-' || c.municipio, 'Centro de votación ' || c.nombre, 'Parque central, ' || c.nombre,
       left(c.municipio, 2), c.municipio, now() - interval '70 days'
FROM demo_centro c CROSS JOIN adminelectoral.election e
WHERE e.code = 'EG-2027'
ORDER BY c.n;

INSERT INTO adminelectoral.polling_table (center_id, code, capacity)
SELECT pc.id, 'M' || mesa, 5
FROM demo_centro c
JOIN adminelectoral.polling_center pc ON pc.municipality_code = c.municipio
CROSS JOIN LATERAL generate_series(1, c.mesas) AS mesa
ORDER BY c.n, mesa;

-- ---------------------------------------------------------------------------
-- Partidos: 3 aprobados, 1 pendiente, 1 observado y 1 rechazado
-- ---------------------------------------------------------------------------
CREATE TEMP TABLE demo_partido
    (n INT, nombre TEXT, siglas TEXT, telefono CHAR(8), representante CHAR(13), estado TEXT, motivo TEXT) ON COMMIT DROP;
INSERT INTO demo_partido VALUES
    (1, 'Alianza Ciudadana', 'ALCI', '55500001', '2884964280101', 'APROBADO', NULL),
    (2, 'Frente Progreso Nacional', 'FPN', '55500002', '3808273800108', 'APROBADO', NULL),
    (3, 'Unidad por Guatemala', 'UPG', '55500003', '4039101180114', 'APROBADO', NULL),
    (4, 'Movimiento Altiplano', 'MOAL', '55500004', '2500251980901', 'PENDIENTE', NULL),
    (5, 'Nueva Ruta', 'NURU', '55500005', '2769550590908', 'OBSERVADO', 'La documentación legal no incluye la firma del representante.'),
    (6, 'Alianza Popular', 'ALPO', '55500006', '2192482140917', 'RECHAZADO', 'La documentación no corresponde a la organización solicitante.');

-- Los objetos se suben a MinIO con el servicio "minio-init" de Compose.
INSERT INTO files.stored_file
    (bucket, object_key, original_name, content_type, size_bytes, visibility, uploaded_by_user_id, created_at)
SELECT 'elections-gt', 'demo/partido-' || p.n || a.sufijo, a.nombre, a.tipo, a.bytes,
       CASE WHEN a.publicable AND p.estado = 'APROBADO' THEN 'PUBLIC' ELSE 'PRIVATE' END,
       u.id, now() - interval '60 days'
FROM demo_partido p
JOIN users.app_user u ON u.cui = p.representante
CROSS JOIN (VALUES
    ('-logo.png',      'logo.png',      'image/png',       406, TRUE),
    ('-documento.pdf', 'documento.pdf', 'application/pdf', 609, FALSE)
) AS a (sufijo, nombre, tipo, bytes, publicable);

INSERT INTO adminelectoral.party
    (election_id, name, acronym, phone, representative_cui, logo_file_id, documentation_file_id,
     status, created_at, updated_at)
SELECT e.id, p.nombre, p.siglas, p.telefono, p.representante, logo.id, documento.id, p.estado,
       now() - interval '60 days',
       CASE WHEN p.estado = 'PENDIENTE' THEN now() - interval '60 days' ELSE now() - interval '50 days' END
FROM demo_partido p
JOIN adminelectoral.election e ON e.code = 'EG-2027'
JOIN files.stored_file logo      ON logo.object_key = 'demo/partido-' || p.n || '-logo.png'
JOIN files.stored_file documento ON documento.object_key = 'demo/partido-' || p.n || '-documento.pdf'
ORDER BY p.n;

-- ---------------------------------------------------------------------------
-- Candidaturas: 3 a presidencia, 2 a alcaldía por municipio y 3 sin aprobar
-- ---------------------------------------------------------------------------
CREATE TEMP TABLE demo_candidatura
    (n INT, partido INT, cui CHAR(13), cargo TEXT, municipio CHAR(4), estado TEXT, motivo TEXT) ON COMMIT DROP;
INSERT INTO demo_candidatura VALUES
    (1, 1, '4346871020201', 'PRESIDENCIA', NULL, 'APROBADO', NULL),
    (2, 2, '4385342250202', 'PRESIDENCIA', NULL, 'APROBADO', NULL),
    (3, 3, '4423813480203', 'PRESIDENCIA', NULL, 'APROBADO', NULL),
    (4, 1, '4231457330206', 'ALCALDIA', '0101', 'APROBADO', NULL),
    (5, 2, '4308399790208', 'ALCALDIA', '0101', 'APROBADO', NULL),
    (6, 2, '4654640860301', 'ALCALDIA', '0102', 'APROBADO', NULL),
    (7, 3, '4693112090302', 'ALCALDIA', '0102', 'APROBADO', NULL),
    (8, 3, '4500755940313', 'ALCALDIA', '0103', 'APROBADO', NULL),
    (9, 1, '4577698400315', 'ALCALDIA', '0103', 'APROBADO', NULL),
    (10, 1, '4616169630316', 'ALCALDIA', '0104', 'APROBADO', NULL),
    (11, 2, '4770054550404', 'ALCALDIA', '0104', 'APROBADO', NULL),
    (12, 2, '4846997010406', 'ALCALDIA', '0105', 'APROBADO', NULL),
    (13, 3, '4885468240407', 'ALCALDIA', '0105', 'APROBADO', NULL),
    (14, 3, '4923939470408', 'ALCALDIA', '0106', 'APROBADO', NULL),
    (15, 1, '4962410700409', 'ALCALDIA', '0106', 'APROBADO', NULL),
    (16, 1, '5039353160507', 'ALCALDIA', '0107', 'APROBADO', NULL),
    (17, 2, '5116295620509', 'ALCALDIA', '0107', 'APROBADO', NULL),
    (18, 2, '5154766850510', 'ALCALDIA', '0108', 'APROBADO', NULL),
    (19, 3, '5193238080511', 'ALCALDIA', '0108', 'APROBADO', NULL),
    (20, 3, '5231709310512', 'ALCALDIA', '0109', 'APROBADO', NULL),
    (21, 1, '5385594230602', 'ALCALDIA', '0109', 'APROBADO', NULL),
    (22, 1, '5424065460603', 'ALCALDIA', '0110', 'APROBADO', NULL),
    (23, 2, '5462536690604', 'ALCALDIA', '0110', 'APROBADO', NULL),
    (24, 2, '5501007920605', 'ALCALDIA', '0111', 'APROBADO', NULL),
    (25, 3, '5308651770614', 'ALCALDIA', '0111', 'APROBADO', NULL),
    (26, 3, '5577950380710', 'ALCALDIA', '0112', 'APROBADO', NULL),
    (27, 1, '5654892840712', 'ALCALDIA', '0112', 'APROBADO', NULL),
    (28, 1, '5693364070713', 'ALCALDIA', '0113', 'APROBADO', NULL),
    (29, 2, '5731835300714', 'ALCALDIA', '0113', 'APROBADO', NULL),
    (30, 2, '5770306530715', 'ALCALDIA', '0114', 'APROBADO', NULL),
    (31, 3, '5924191450802', 'ALCALDIA', '0114', 'APROBADO', NULL),
    (32, 3, '5962662680803', 'ALCALDIA', '0115', 'APROBADO', NULL),
    (33, 1, '6001133910804', 'ALCALDIA', '0115', 'APROBADO', NULL),
    (34, 1, '6039605140805', 'ALCALDIA', '0116', 'APROBADO', NULL),
    (35, 2, '5847248990808', 'ALCALDIA', '0116', 'APROBADO', NULL),
    (36, 2, '6116547601014', 'ALCALDIA', '0117', 'APROBADO', NULL),
    (37, 3, '6193490061016', 'ALCALDIA', '0117', 'APROBADO', NULL),
    (38, 3, '6231961291017', 'ALCALDIA', '0901', 'APROBADO', NULL),
    (39, 1, '6270432521018', 'ALCALDIA', '0901', 'APROBADO', NULL),
    (40, 1, '6308903751019', 'ALCALDIA', '0902', 'APROBADO', NULL),
    (41, 2, '6462788671102', 'ALCALDIA', '0902', 'APROBADO', NULL),
    (42, 2, '6501259901103', 'ALCALDIA', '0904', 'APROBADO', NULL),
    (43, 3, '6539731131104', 'ALCALDIA', '0904', 'APROBADO', NULL),
    (44, 3, '6578202361105', 'ALCALDIA', '0905', 'APROBADO', NULL),
    (45, 1, '6385846211109', 'ALCALDIA', '0905', 'APROBADO', NULL),
    (46, 1, '6655144821213', 'ALCALDIA', '0906', 'APROBADO', NULL),
    (47, 2, '6732087281215', 'ALCALDIA', '0906', 'APROBADO', NULL),
    (48, 2, '6770558511216', 'ALCALDIA', '0907', 'APROBADO', NULL),
    (49, 3, '6809029741217', 'ALCALDIA', '0907', 'APROBADO', NULL),
    (50, 3, '6847500971218', 'ALCALDIA', '0908', 'APROBADO', NULL),
    (51, 1, '6924443431308', 'ALCALDIA', '0908', 'APROBADO', NULL),
    (52, 1, '7001385891310', 'ALCALDIA', '0909', 'APROBADO', NULL),
    (53, 2, '7039857121311', 'ALCALDIA', '0909', 'APROBADO', NULL),
    (54, 2, '7078328351312', 'ALCALDIA', '0910', 'APROBADO', NULL),
    (55, 3, '7116799581313', 'ALCALDIA', '0910', 'APROBADO', NULL),
    (56, 3, '7232213271401', 'ALCALDIA', '0911', 'APROBADO', NULL),
    (57, 1, '7270684501402', 'ALCALDIA', '0911', 'APROBADO', NULL),
    (58, 1, '7309155731403', 'ALCALDIA', '0912', 'APROBADO', NULL),
    (59, 2, '7347626961404', 'ALCALDIA', '0912', 'APROBADO', NULL),
    (60, 2, '7463040651502', 'ALCALDIA', '0914', 'APROBADO', NULL),
    (61, 3, '7501511881503', 'ALCALDIA', '0914', 'APROBADO', NULL),
    (62, 3, '7539983111504', 'ALCALDIA', '0915', 'APROBADO', NULL),
    (63, 1, '7578454341505', 'ALCALDIA', '0915', 'APROBADO', NULL),
    (64, 1, '7386098191508', 'ALCALDIA', '0916', 'APROBADO', NULL),
    (65, 2, '7616925571605', 'ALCALDIA', '0916', 'APROBADO', NULL),
    (66, 2, '7732339261608', 'ALCALDIA', '0917', 'APROBADO', NULL),
    (67, 3, '7770810491609', 'ALCALDIA', '0917', 'APROBADO', NULL),
    (68, 3, '7809281721610', 'ALCALDIA', '0919', 'APROBADO', NULL),
    (69, 1, '8040109101701', 'ALCALDIA', '0919', 'APROBADO', NULL),
    (70, 1, '7847752951710', 'ALCALDIA', '0921', 'APROBADO', NULL),
    (71, 2, '7924695411712', 'ALCALDIA', '0921', 'APROBADO', NULL),
    (72, 2, '8001637871714', 'ALCALDIA', '0922', 'APROBADO', NULL),
    (73, 3, '8155522791802', 'ALCALDIA', '0922', 'APROBADO', NULL),
    (74, 3, '8193994021803', 'ALCALDIA', '0924', 'APROBADO', NULL),
    (75, 1, '8078580331805', 'ALCALDIA', '0924', 'APROBADO', NULL),
    (76, 3, '8270936481805', 'ALCALDIA', '0101', 'PENDIENTE', NULL),
    (77, 1, '8386350171902', 'ALCALDIA', '0102', 'OBSERVADO', 'La fotografía no permite identificar a la persona.'),
    (78, 2, '8424821401903', 'ALCALDIA', '0103', 'RECHAZADO', 'El documento legal corresponde a otra persona.');

INSERT INTO files.stored_file
    (bucket, object_key, original_name, content_type, size_bytes, visibility, uploaded_by_user_id, created_at)
SELECT 'elections-gt', 'demo/candidatura-' || c.n || a.sufijo, a.nombre, a.tipo, a.bytes,
       CASE WHEN a.publicable AND c.estado = 'APROBADO' THEN 'PUBLIC' ELSE 'PRIVATE' END,
       u.id, now() - interval '40 days'
FROM demo_candidatura c
JOIN demo_partido p ON p.n = c.partido
JOIN users.app_user u ON u.cui = p.representante
CROSS JOIN (VALUES
    ('-foto.png',      'foto.png',      'image/png',       401, TRUE),
    ('-documento.pdf', 'documento.pdf', 'application/pdf', 609, FALSE)
) AS a (sufijo, nombre, tipo, bytes, publicable);

INSERT INTO adminelectoral.candidacy
    (election_id, party_id, citizen_cui, position, municipality_code, photo_file_id,
     legal_document_file_id, status, created_at, updated_at)
SELECT party.election_id, party.id, c.cui, c.cargo, c.municipio, foto.id, documento.id, c.estado,
       now() - interval '40 days',
       CASE WHEN c.estado = 'PENDIENTE' THEN now() - interval '40 days' ELSE now() - interval '35 days' END
FROM demo_candidatura c
JOIN demo_partido p ON p.n = c.partido
JOIN adminelectoral.party party ON party.acronym = p.siglas
JOIN files.stored_file foto      ON foto.object_key = 'demo/candidatura-' || c.n || '-foto.png'
JOIN files.stored_file documento ON documento.object_key = 'demo/candidatura-' || c.n || '-documento.pdf'
ORDER BY c.n;

-- ---------------------------------------------------------------------------
-- Historial de revisiones
-- ---------------------------------------------------------------------------
-- Alta de cada solicitud, a nombre del representante.
INSERT INTO adminelectoral.review_history (party_id, new_status, actor_user_id, acted_at)
SELECT party.id, 'PENDIENTE', u.id, party.created_at
FROM adminelectoral.party party JOIN users.app_user u ON u.cui = party.representative_cui;

INSERT INTO adminelectoral.review_history (candidacy_id, new_status, actor_user_id, acted_at)
SELECT c.id, 'PENDIENTE', u.id, c.created_at
FROM adminelectoral.candidacy c
JOIN adminelectoral.party party ON party.id = c.party_id
JOIN users.app_user u ON u.cui = party.representative_cui;

-- El tercer partido aprobado muestra el ciclo completo: observado, corregido y aprobado.
INSERT INTO adminelectoral.review_history
    (party_id, previous_status, new_status, reason, actor_user_id, acted_at)
SELECT party.id, 'PENDIENTE', 'OBSERVADO', 'El logotipo enviado no es legible.', u.id, now() - interval '57 days'
FROM adminelectoral.party party CROSS JOIN users.app_user u
WHERE party.acronym = 'UPG' AND u.username = 'revisor1';

INSERT INTO adminelectoral.review_history (party_id, previous_status, new_status, actor_user_id, acted_at)
SELECT party.id, 'OBSERVADO', 'PENDIENTE', u.id, now() - interval '54 days'
FROM adminelectoral.party party JOIN users.app_user u ON u.cui = party.representative_cui
WHERE party.acronym = 'UPG';

-- Resolución de los revisores.
INSERT INTO adminelectoral.review_history
    (party_id, previous_status, new_status, reason, actor_user_id, acted_at)
SELECT party.id, 'PENDIENTE', p.estado, p.motivo, u.id, party.updated_at
FROM demo_partido p
JOIN adminelectoral.party party ON party.acronym = p.siglas
CROSS JOIN users.app_user u
WHERE p.estado <> 'PENDIENTE' AND u.username = 'revisor1';

INSERT INTO adminelectoral.review_history
    (candidacy_id, previous_status, new_status, reason, actor_user_id, acted_at)
SELECT candidacy.id, 'PENDIENTE', c.estado, c.motivo, u.id, candidacy.updated_at
FROM demo_candidatura c
JOIN adminelectoral.candidacy candidacy ON candidacy.citizen_cui = c.cui
CROSS JOIN users.app_user u
WHERE c.estado <> 'PENDIENTE' AND u.username = 'revisor2';

-- ---------------------------------------------------------------------------
-- Padrón: los 50 ciudadanos, repartidos entre las mesas de su municipio
-- ---------------------------------------------------------------------------
INSERT INTO adminelectoral.voter_registration
    (election_id, citizen_cui, table_id, municipality_code, enabled, verified_at, registered_at)
SELECT mesa.election_id, c.cui, mesa.id, c.municipio, TRUE, now() - interval '20 days', now() - interval '20 days'
FROM (SELECT cui, municipio, n, row_number() OVER (PARTITION BY municipio ORDER BY n) - 1 AS orden
      FROM demo_ciudadano) c
JOIN (SELECT t.id, pc.election_id, pc.municipality_code,
             row_number() OVER (PARTITION BY pc.municipality_code ORDER BY t.id) - 1 AS orden,
             count(*) OVER (PARTITION BY pc.municipality_code) AS total
      FROM adminelectoral.polling_table t
      JOIN adminelectoral.polling_center pc ON pc.id = t.center_id) mesa
  ON mesa.municipality_code = c.municipio AND mesa.orden = c.orden % mesa.total
ORDER BY c.n;

UPDATE adminelectoral.polling_table t
SET occupied = (SELECT count(*) FROM adminelectoral.voter_registration v WHERE v.table_id = t.id);

-- ---------------------------------------------------------------------------
-- Votos: 30 participaciones y 30 papeletas; quedan 20 ciudadanos para votar en vivo
-- ---------------------------------------------------------------------------
INSERT INTO voting.participation (election_id, citizen_cui, table_id, voted_at)
SELECT v.election_id, v.citizen_cui, v.table_id, now() - interval '30 minutes'
FROM demo_ciudadano c
JOIN adminelectoral.voter_registration v ON v.citizen_cui = c.cui
WHERE c.ya_voto;

-- Las papeletas parten solo del número de votos por municipio, nunca de quién los emitió.
CREATE TEMP TABLE demo_papeleta ON COMMIT DROP AS
SELECT gen_random_uuid() AS id, m.municipio,
       row_number() OVER (ORDER BY m.municipio, voto) AS n
FROM (SELECT municipio, count(*) AS votos FROM demo_ciudadano WHERE ya_voto GROUP BY municipio) m
CROSS JOIN LATERAL generate_series(1, m.votos) AS voto;

INSERT INTO voting.ballot (id, election_id, municipality_code)
SELECT p.id, e.id, p.municipio
FROM demo_papeleta p JOIN adminelectoral.election e ON e.code = 'EG-2027'
ORDER BY p.id;

-- Reparto fijo: cada décima papeleta es voto en blanco en ambos cargos.
INSERT INTO voting.ballot_selection (ballot_id, position, candidacy_id, is_blank)
SELECT p.id, cargo.nombre, elegida.id, elegida.id IS NULL
FROM demo_papeleta p
CROSS JOIN (VALUES ('PRESIDENCIA'), ('ALCALDIA')) AS cargo (nombre)
LEFT JOIN LATERAL (
    SELECT o.id
    FROM (SELECT c.id, row_number() OVER (ORDER BY c.id) - 1 AS orden, count(*) OVER () AS total
          FROM adminelectoral.candidacy c
          WHERE c.status = 'APROBADO'
            AND c.position = cargo.nombre
            AND (c.municipality_code IS NULL OR c.municipality_code = p.municipio)) o
    WHERE p.n % 10 <> 0 AND o.orden = (p.n * p.n + p.n / 4) % o.total
) elegida ON TRUE
ORDER BY p.id;
