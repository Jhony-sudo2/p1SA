-- Datos ficticios minimos del enunciado: eleccion ELEC-CARGA-2027 completa y PUBLICADA.
--
-- Lo ejecuta DemoElectionDataLoader (perfil demo) al arrancar la aplicacion, en una sola transaccion
-- y solo si la eleccion no existe; no hace falta ejecutar nada a mano. Requiere las 51 cuentas del
-- perfil demo (db/demo/R__demo_citizen_accounts.sql) y las cuentas iniciales de administrador y
-- revisor (INITIAL_USERS_ENABLED=true), que figuran como autores de los cambios de estado y revisiones.
--
-- Reproduce lo que hacia el antiguo script de carga por la API (mismos CUI del RENAP del curso,
-- fechas y decisiones), para que la base quede igual que si el flujo se hubiera ejecutado:
--   * 6 partidos: 3 APROBADO, 1 PENDIENTE, 1 OBSERVADO, 1 RECHAZADO (con historial de revision)
--   * 45 candidaturas: 3 presidencias y 39 alcaldias APROBADO, 1 PENDIENTE, 1 OBSERVADO, 1 RECHAZADO
--   * 39 centros y 39 mesas en 39 municipios de 6 departamentos; cada ciudadano queda en la
--     mesa del municipio donde reside segun RENAP
--   * 50 empadronados y 30 papeletas aceptadas (la papeleta no guarda al votante: secreto del voto)
--   * resultados DEFINITIVO calculados como el escrutinio de la aplicacion (CloseAndTallyUseCase)
--
-- Marcadores que reemplaza el cargador con los archivos de ejemplo que sube a Silo/MinIO:
--   ${logo_publico}, ${logo_privado}, ${foto_publica}, ${foto_privada}, ${documento}
-- (al aprobar, la aplicacion publica el logo del partido y la foto de la candidatura).

-- ---------------------------------------------------------------- datos de entrada
CREATE TEMP TABLE demo_municipio (orden INT, municipality_code VARCHAR(10)) ON COMMIT DROP;
INSERT INTO demo_municipio (orden, municipality_code) VALUES
    (1, '0905'),
    (2, '0907'),
    (3, '0102'),
    (4, '0105'),
    (5, '0914'),
    (6, '0109'),
    (7, '0110'),
    (8, '0112'),
    (9, '0113'),
    (10, '0115'),
    (11, '0116'),
    (12, '0117'),
    (13, '0101'),
    (14, '0103'),
    (15, '0104'),
    (16, '0106'),
    (17, '0107'),
    (18, '0108'),
    (19, '0111'),
    (20, '0114'),
    (21, '0201'),
    (22, '0202'),
    (23, '0203'),
    (24, '0206'),
    (25, '0208'),
    (26, '0301'),
    (27, '0302'),
    (28, '0313'),
    (29, '0315'),
    (30, '0316'),
    (31, '0404'),
    (32, '0406'),
    (33, '0407'),
    (34, '0408'),
    (35, '0409'),
    (36, '0507'),
    (37, '0509'),
    (38, '0510'),
    (39, '0511');

CREATE TEMP TABLE demo_partido (orden INT, name VARCHAR(100), acronym VARCHAR(10), representative_cui VARCHAR(20),
    state VARCHAR(20), reason TEXT) ON COMMIT DROP;
INSERT INTO demo_partido (orden, name, acronym, representative_cui, state, reason) VALUES
    (1, 'Partido Alianza Democratica', 'PAD', '0010043860905', 'APROBADO', NULL),
    (2, 'Movimiento Union Nacional', 'MUN', '2923435510102', 'APROBADO', NULL),
    (3, 'Frente Progresista Ciudadano', 'FPC', '3038849200105', 'APROBADO', NULL),
    (4, 'Partido Verde Comunitario', 'PVC', '3846745030109', 'PENDIENTE', NULL),
    (5, 'Coalicion Esperanza Rural', 'CER', '3231205350110', 'OBSERVADO', 'Falta el acta notarial de constitucion'),
    (6, 'Union Patriotica Independiente', 'UPI', '3885216260110', 'RECHAZADO', 'La documentacion no corresponde al partido');

CREATE TEMP TABLE demo_candidatura (orden INT, partido INT, candidate_cui VARCHAR(20), public_office VARCHAR(20),
    municipality_code VARCHAR(10), state VARCHAR(20), reason TEXT) ON COMMIT DROP;
INSERT INTO demo_candidatura (orden, partido, candidate_cui, public_office, municipality_code, state, reason) VALUES
    (1, 1, '0100155920907', 'PRESIDENCIA', NULL, 'APROBADO', NULL),
    (2, 2, '0100292350914', 'PRESIDENCIA', NULL, 'APROBADO', NULL),
    (3, 3, '2115539680915', 'PRESIDENCIA', NULL, 'APROBADO', NULL),
    (4, 1, '2154010910916', 'ALCALDIA', '0905', 'APROBADO', NULL),
    (5, 2, '2192482140917', 'ALCALDIA', '0907', 'APROBADO', NULL),
    (6, 3, '2269424600919', 'ALCALDIA', '0102', 'APROBADO', NULL),
    (7, 1, '2346367060921', 'ALCALDIA', '0105', 'APROBADO', NULL),
    (8, 2, '2384838290922', 'ALCALDIA', '0914', 'APROBADO', NULL),
    (9, 3, '2461780750924', 'ALCALDIA', '0109', 'APROBADO', NULL),
    (10, 1, '2500251980901', 'ALCALDIA', '0110', 'APROBADO', NULL),
    (11, 2, '2538723210902', 'ALCALDIA', '0112', 'APROBADO', NULL),
    (12, 3, '2615665670904', 'ALCALDIA', '0113', 'APROBADO', NULL),
    (13, 1, '2654136900905', 'ALCALDIA', '0115', 'APROBADO', NULL),
    (14, 2, '2692608130906', 'ALCALDIA', '0116', 'APROBADO', NULL),
    (15, 3, '2731079360907', 'ALCALDIA', '0117', 'APROBADO', NULL),
    (16, 1, '2769550590908', 'ALCALDIA', '0101', 'APROBADO', NULL),
    (17, 2, '2808021820909', 'ALCALDIA', '0103', 'APROBADO', NULL),
    (18, 3, '2884964280101', 'ALCALDIA', '0104', 'APROBADO', NULL),
    (19, 1, '3000377970104', 'ALCALDIA', '0106', 'APROBADO', NULL),
    (20, 2, '3077320430106', 'ALCALDIA', '0107', 'APROBADO', NULL),
    (21, 3, '3192734120109', 'ALCALDIA', '0108', 'APROBADO', NULL),
    (22, 1, '3269676580111', 'ALCALDIA', '0111', 'APROBADO', NULL),
    (23, 2, '3308147810112', 'ALCALDIA', '0114', 'APROBADO', NULL),
    (24, 3, '3346619040113', 'ALCALDIA', '0201', 'APROBADO', NULL),
    (25, 1, '3423561500115', 'ALCALDIA', '0202', 'APROBADO', NULL),
    (26, 2, '3462032730116', 'ALCALDIA', '0203', 'APROBADO', NULL),
    (27, 3, '3500503960117', 'ALCALDIA', '0206', 'APROBADO', NULL),
    (28, 1, '3577446420102', 'ALCALDIA', '0208', 'APROBADO', NULL),
    (29, 2, '3615917650103', 'ALCALDIA', '0301', 'APROBADO', NULL),
    (30, 3, '3692860110105', 'ALCALDIA', '0302', 'APROBADO', NULL),
    (31, 1, '3769802570107', 'ALCALDIA', '0313', 'APROBADO', NULL),
    (32, 2, '3808273800108', 'ALCALDIA', '0315', 'APROBADO', NULL),
    (33, 3, '3962158720112', 'ALCALDIA', '0316', 'APROBADO', NULL),
    (34, 1, '4000629950113', 'ALCALDIA', '0404', 'APROBADO', NULL),
    (35, 2, '4039101180114', 'ALCALDIA', '0406', 'APROBADO', NULL),
    (36, 3, '4077572410115', 'ALCALDIA', '0407', 'APROBADO', NULL),
    (37, 1, '4116043640116', 'ALCALDIA', '0408', 'APROBADO', NULL),
    (38, 2, '4154514870117', 'ALCALDIA', '0409', 'APROBADO', NULL),
    (39, 3, '4231457330206', 'ALCALDIA', '0507', 'APROBADO', NULL),
    (40, 1, '4308399790208', 'ALCALDIA', '0509', 'APROBADO', NULL),
    (41, 2, '4346871020201', 'ALCALDIA', '0510', 'APROBADO', NULL),
    (42, 3, '4385342250202', 'ALCALDIA', '0511', 'APROBADO', NULL),
    (43, 2, '4423813480203', 'ALCALDIA', '0905', 'PENDIENTE', NULL),
    (44, 3, '4500755940313', 'ALCALDIA', '0907', 'OBSERVADO', 'La fotografia no es legible'),
    (45, 1, '4577698400315', 'ALCALDIA', '0102', 'RECHAZADO', 'La constancia legal esta vencida');

-- Empadronados: municipio de residencia segun RENAP y fecha de empadronamiento (America/Guatemala).
CREATE TEMP TABLE demo_votante (orden INT, cui VARCHAR(20), municipality_code VARCHAR(10), registered_at TIMESTAMPTZ)
    ON COMMIT DROP;
INSERT INTO demo_votante (orden, cui, municipality_code, registered_at) VALUES
    (1, '0010043860905', '0905', '2027-02-11 00:00:00-06'),
    (2, '0100155920907', '0907', '2027-02-12 00:00:00-06'),
    (3, '2654136900905', '0905', '2027-02-13 00:00:00-06'),
    (4, '2731079360907', '0907', '2027-02-14 00:00:00-06'),
    (5, '2923435510102', '0102', '2027-02-15 00:00:00-06'),
    (6, '3038849200105', '0105', '2027-02-16 00:00:00-06'),
    (7, '3577446420102', '0102', '2027-02-17 00:00:00-06'),
    (8, '3692860110105', '0105', '2027-02-18 00:00:00-06'),
    (9, '0100292350914', '0914', '2027-02-19 00:00:00-06'),
    (10, '3192734120109', '0109', '2027-02-20 00:00:00-06'),
    (11, '3846745030109', '0109', '2027-02-21 00:00:00-06'),
    (12, '3231205350110', '0110', '2027-02-22 00:00:00-06'),
    (13, '3885216260110', '0110', '2027-02-23 00:00:00-06'),
    (14, '3308147810112', '0112', '2027-02-24 00:00:00-06'),
    (15, '3962158720112', '0112', '2027-02-25 00:00:00-06'),
    (16, '3346619040113', '0113', '2027-02-26 00:00:00-06'),
    (17, '4000629950113', '0113', '2027-02-27 00:00:00-06'),
    (18, '3423561500115', '0115', '2027-02-10 00:00:00-06'),
    (19, '4077572410115', '0115', '2027-02-11 00:00:00-06'),
    (20, '3462032730116', '0116', '2027-02-12 00:00:00-06'),
    (21, '4116043640116', '0116', '2027-02-13 00:00:00-06'),
    (22, '3500503960117', '0117', '2027-02-14 00:00:00-06'),
    (23, '4154514870117', '0117', '2027-02-15 00:00:00-06'),
    (24, '2884964280101', '0101', '2027-02-16 00:00:00-06'),
    (25, '3615917650103', '0103', '2027-02-17 00:00:00-06'),
    (26, '3000377970104', '0104', '2027-02-18 00:00:00-06'),
    (27, '3077320430106', '0106', '2027-02-19 00:00:00-06'),
    (28, '3769802570107', '0107', '2027-02-20 00:00:00-06'),
    (29, '3808273800108', '0108', '2027-02-21 00:00:00-06'),
    (30, '3269676580111', '0111', '2027-02-22 00:00:00-06'),
    (31, '4039101180114', '0114', '2027-02-23 00:00:00-06'),
    (32, '4346871020201', '0201', '2027-02-24 00:00:00-06'),
    (33, '4385342250202', '0202', '2027-02-25 00:00:00-06'),
    (34, '4423813480203', '0203', '2027-02-26 00:00:00-06'),
    (35, '4231457330206', '0206', '2027-02-27 00:00:00-06'),
    (36, '4308399790208', '0208', '2027-02-10 00:00:00-06'),
    (37, '4654640860301', '0301', '2027-02-11 00:00:00-06'),
    (38, '4693112090302', '0302', '2027-02-12 00:00:00-06'),
    (39, '4500755940313', '0313', '2027-02-13 00:00:00-06'),
    (40, '4577698400315', '0315', '2027-02-14 00:00:00-06'),
    (41, '4616169630316', '0316', '2027-02-15 00:00:00-06'),
    (42, '4770054550404', '0404', '2027-02-16 00:00:00-06'),
    (43, '4846997010406', '0406', '2027-02-17 00:00:00-06'),
    (44, '4885468240407', '0407', '2027-02-18 00:00:00-06'),
    (45, '4923939470408', '0408', '2027-02-19 00:00:00-06'),
    (46, '4962410700409', '0409', '2027-02-20 00:00:00-06'),
    (47, '5039353160507', '0507', '2027-02-21 00:00:00-06'),
    (48, '5116295620509', '0509', '2027-02-22 00:00:00-06'),
    (49, '5154766850510', '0510', '2027-02-23 00:00:00-06'),
    (50, '5193238080511', '0511', '2027-02-24 00:00:00-06');

-- Papeletas: partido de la presidencia elegida (NULL = en blanco) y si la alcaldia va en blanco.
CREATE TEMP TABLE demo_voto (orden INT, cui VARCHAR(20), presidencia_partido INT, alcaldia_en_blanco BOOLEAN,
    voted_at TIMESTAMPTZ, ballot_token VARCHAR(36) DEFAULT gen_random_uuid()::text) ON COMMIT DROP;
INSERT INTO demo_voto (orden, cui, presidencia_partido, alcaldia_en_blanco, voted_at) VALUES
    (1, '0010043860905', 1, FALSE, '2027-04-11 08:00:00-06'),
    (2, '0100155920907', 2, FALSE, '2027-04-11 08:10:00-06'),
    (3, '2654136900905', 1, FALSE, '2027-04-11 08:20:00-06'),
    (4, '2731079360907', 3, FALSE, '2027-04-11 08:30:00-06'),
    (5, '2923435510102', NULL, FALSE, '2027-04-11 08:40:00-06'),
    (6, '3038849200105', 2, FALSE, '2027-04-11 08:50:00-06'),
    (7, '3577446420102', 1, TRUE, '2027-04-11 09:00:00-06'),
    (8, '3692860110105', 3, FALSE, '2027-04-11 09:10:00-06'),
    (9, '0100292350914', 2, FALSE, '2027-04-11 09:20:00-06'),
    (10, '3192734120109', 1, FALSE, '2027-04-11 09:30:00-06'),
    (11, '3846745030109', 1, FALSE, '2027-04-11 09:40:00-06'),
    (12, '3231205350110', 2, FALSE, '2027-04-11 09:50:00-06'),
    (13, '3885216260110', 1, FALSE, '2027-04-11 10:00:00-06'),
    (14, '3308147810112', 3, TRUE, '2027-04-11 10:10:00-06'),
    (15, '3962158720112', NULL, FALSE, '2027-04-11 10:20:00-06'),
    (16, '3346619040113', 2, FALSE, '2027-04-11 10:30:00-06'),
    (17, '4000629950113', 1, FALSE, '2027-04-11 10:40:00-06'),
    (18, '3423561500115', 3, FALSE, '2027-04-11 10:50:00-06'),
    (19, '4077572410115', 2, FALSE, '2027-04-11 11:00:00-06'),
    (20, '3462032730116', 1, FALSE, '2027-04-11 11:10:00-06'),
    (21, '4116043640116', 1, TRUE, '2027-04-11 11:20:00-06'),
    (22, '3500503960117', 2, FALSE, '2027-04-11 11:30:00-06'),
    (23, '4154514870117', 1, FALSE, '2027-04-11 11:40:00-06'),
    (24, '2884964280101', 3, FALSE, '2027-04-11 11:50:00-06'),
    (25, '3615917650103', NULL, FALSE, '2027-04-11 12:00:00-06'),
    (26, '3000377970104', 2, FALSE, '2027-04-11 12:10:00-06'),
    (27, '3077320430106', 1, FALSE, '2027-04-11 12:20:00-06'),
    (28, '3769802570107', 3, TRUE, '2027-04-11 12:30:00-06'),
    (29, '3808273800108', 2, FALSE, '2027-04-11 12:40:00-06'),
    (30, '3269676580111', 1, FALSE, '2027-04-11 12:50:00-06');

-- ---------------------------------------------------------------- eleccion y calendario
INSERT INTO elections.elections (code, name, party_registration_deadline, candidacy_registration_deadline,
    voter_registration_deadline, start_date, end_date, state, created_at, updated_at, version)
VALUES ('ELEC-CARGA-2027', 'Elecciones generales de carga 2027', '2027-01-05 23:59:00-06',
    '2027-02-05 23:59:00-06', '2027-03-05 23:59:00-06', '2027-04-11 07:00:00-06', '2027-04-11 17:00:00-06',
    'PUBLICADA', '2026-12-20 08:00:00-06', '2027-04-12 09:00:00-06', 4);

CREATE TEMP TABLE demo_ref ON COMMIT DROP AS
SELECT e.id AS election_id,
       (SELECT min(u.id) FROM users.users u WHERE u.role = 'ADMIN') AS admin_id,
       (SELECT min(u.id) FROM users.users u WHERE u.role = 'REVIEWER') AS reviewer_id
FROM elections.elections e
WHERE e.code = 'ELEC-CARGA-2027';

INSERT INTO elections.election_change (election_id, previous_state, new_state, changed_at, changed_by_user_id)
SELECT r.election_id, c.previous_state, c.new_state, c.changed_at, r.admin_id
FROM demo_ref r
CROSS JOIN (VALUES
    (1, 'CONFIGURACION', 'PROGRAMADA', TIMESTAMPTZ '2027-02-06 08:00:00-06'),
    (2, 'PROGRAMADA', 'ABIERTA', TIMESTAMPTZ '2027-04-11 07:00:00-06'),
    (3, 'ABIERTA', 'CERRADA', TIMESTAMPTZ '2027-04-11 17:00:00-06'),
    (4, 'CERRADA', 'PUBLICADA', TIMESTAMPTZ '2027-04-12 09:00:00-06')
) AS c(orden, previous_state, new_state, changed_at)
ORDER BY c.orden;

-- ---------------------------------------------------------------- centros de votacion y mesas
INSERT INTO elections.polling_station (election_id, code, name, address, department_code, municipality_code,
    created_at)
SELECT r.election_id, 'CV-' || m.municipality_code || '-01',
       'Escuela Oficial Urbana Mixta ' || m.municipality_code,
       'Calle principal, municipio ' || m.municipality_code,
       left(m.municipality_code, 2), m.municipality_code, TIMESTAMPTZ '2026-12-21 09:00:00-06'
FROM demo_municipio m
CROSS JOIN demo_ref r
ORDER BY m.orden;

-- Capacidad 30; la columna guarda los lugares libres (cada empadronamiento la reduce en 1).
INSERT INTO elections.electoral_table (polling_station_id, code, capacity, created_at)
SELECT ps.id, 'MESA-01',
       30 - (SELECT count(*) FROM demo_votante v WHERE v.municipality_code = m.municipality_code),
       TIMESTAMPTZ '2026-12-21 09:30:00-06'
FROM demo_municipio m
JOIN elections.polling_station ps ON ps.municipality_code = m.municipality_code
JOIN demo_ref r ON r.election_id = ps.election_id
ORDER BY m.orden;

-- ---------------------------------------------------------------- partidos politicos
INSERT INTO elections.political_party (code, election_id, created_by_user_id, name, acronym, logo_file_id,
    documentation_file_id, phone, state, created_at, updated_at, version)
SELECT 'PAR-' || upper(gen_random_uuid()::text), r.election_id, u.id, p.name, p.acronym,
       CASE WHEN p.state = 'APROBADO' THEN '${logo_publico}' ELSE '${logo_privado}' END,
       '${documento}', (55552000 + p.orden - 1)::text, p.state, TIMESTAMPTZ '2027-01-02 10:00:00-06',
       CASE WHEN p.state = 'PENDIENTE' THEN NULL ELSE TIMESTAMPTZ '2027-01-03 09:00:00-06' END,
       CASE WHEN p.state = 'PENDIENTE' THEN 0 ELSE 1 END
FROM demo_partido p
JOIN users.users u ON u.cui = p.representative_cui
CROSS JOIN demo_ref r
ORDER BY p.orden;

INSERT INTO elections.review_history (political_party_id, previous_state, new_state, reason, reviewed_by_user_id,
    reviewed_at)
SELECT pp.id, 'PENDIENTE', p.state, p.reason, r.reviewer_id, TIMESTAMPTZ '2027-01-03 09:00:00-06'
FROM demo_partido p
JOIN demo_ref r ON TRUE
JOIN elections.political_party pp ON pp.election_id = r.election_id AND pp.acronym = p.acronym
WHERE p.state <> 'PENDIENTE'
ORDER BY p.orden;

-- ---------------------------------------------------------------- candidaturas
INSERT INTO elections.candidacy (election_id, political_party_id, created_by_user_id, candidate_cui, public_office,
    municipality_code, photo_file_id, legal_document_file_id, state, created_at, updated_at, version)
SELECT r.election_id, pp.id, pp.created_by_user_id, c.candidate_cui, c.public_office, c.municipality_code,
       CASE WHEN c.state = 'APROBADO' THEN '${foto_publica}' ELSE '${foto_privada}' END,
       '${documento}', c.state, TIMESTAMPTZ '2027-01-20 10:00:00-06',
       CASE WHEN c.state = 'PENDIENTE' THEN NULL ELSE TIMESTAMPTZ '2027-01-25 09:00:00-06' END,
       CASE WHEN c.state = 'PENDIENTE' THEN 0 ELSE 1 END
FROM demo_candidatura c
JOIN demo_partido p ON p.orden = c.partido
JOIN demo_ref r ON TRUE
JOIN elections.political_party pp ON pp.election_id = r.election_id AND pp.acronym = p.acronym
ORDER BY c.orden;

INSERT INTO elections.review_history (candidacy_id, previous_state, new_state, reason, reviewed_by_user_id,
    reviewed_at)
SELECT ca.id, 'PENDIENTE', c.state, c.reason, r.reviewer_id, TIMESTAMPTZ '2027-01-25 09:00:00-06'
FROM demo_candidatura c
JOIN demo_ref r ON TRUE
JOIN elections.candidacy ca ON ca.election_id = r.election_id AND ca.candidate_cui = c.candidate_cui
WHERE c.state <> 'PENDIENTE'
ORDER BY c.orden;

-- ---------------------------------------------------------------- empadronamiento
INSERT INTO votaciones.electoral_registration (election_id, user_id, electoral_table_id, department_code,
    municipality_code, enabled_at_registration, registered_at)
SELECT r.election_id, u.id, et.id, left(v.municipality_code, 2), v.municipality_code, TRUE, v.registered_at
FROM demo_votante v
JOIN users.users u ON u.cui = v.cui
JOIN demo_ref r ON TRUE
JOIN elections.polling_station ps ON ps.election_id = r.election_id AND ps.municipality_code = v.municipality_code
JOIN elections.electoral_table et ON et.polling_station_id = ps.id
ORDER BY v.orden;

-- ---------------------------------------------------------------- votacion
INSERT INTO votaciones.voter_participation (election_id, user_id, electoral_table_id, voted_at)
SELECT er.election_id, er.user_id, er.electoral_table_id, vo.voted_at
FROM demo_voto vo
JOIN users.users u ON u.cui = vo.cui
JOIN demo_ref r ON TRUE
JOIN votaciones.electoral_registration er ON er.election_id = r.election_id AND er.user_id = u.id
ORDER BY vo.orden;

-- Papeleta anonima: solo token aleatorio, municipio y dia; se inserta en orden aleatorio para que no
-- coincida con el orden de voter_participation.
INSERT INTO votaciones.ballot (ballot_token, election_id, municipality_code, created_at)
SELECT vo.ballot_token, r.election_id, v.municipality_code, TIMESTAMPTZ '2027-04-11 00:00:00+00'
FROM demo_voto vo
JOIN demo_votante v ON v.cui = vo.cui
CROSS JOIN demo_ref r
ORDER BY random();

INSERT INTO votaciones.ballot_selection (ballot_id, public_office, candidacy_id, is_blank)
SELECT b.id, s.public_office, s.candidacy_id, s.candidacy_id IS NULL
FROM demo_voto vo
JOIN votaciones.ballot b ON b.ballot_token = vo.ballot_token
JOIN demo_ref r ON TRUE
CROSS JOIN LATERAL (
    SELECT 'PRESIDENCIA'::varchar AS public_office,
           (SELECT ca.id FROM elections.candidacy ca
            JOIN elections.political_party pp ON pp.id = ca.political_party_id
            JOIN demo_partido p ON p.acronym = pp.acronym
            WHERE ca.election_id = r.election_id AND ca.public_office = 'PRESIDENCIA'
              AND ca.state = 'APROBADO' AND p.orden = vo.presidencia_partido) AS candidacy_id
    UNION ALL
    SELECT 'ALCALDIA'::varchar,
           (SELECT ca.id FROM elections.candidacy ca
            WHERE ca.election_id = r.election_id AND ca.public_office = 'ALCALDIA' AND ca.state = 'APROBADO'
              AND ca.municipality_code = b.municipality_code AND NOT vo.alcaldia_en_blanco)
) AS s
ORDER BY random();

-- ---------------------------------------------------------------- escrutinio y resultados DEFINITIVO
-- Mismo calculo que CloseAndTallyUseCase: presidencia nacional, por departamento y por municipio, y
-- alcaldia por municipio; porcentaje sobre las papeletas del ambito, con 2 decimales (HALF_UP).
CREATE TEMP TABLE demo_municipio_departamento ON COMMIT DROP AS
SELECT DISTINCT ps.municipality_code, ps.department_code
FROM elections.polling_station ps
JOIN demo_ref r ON r.election_id = ps.election_id;

CREATE TEMP TABLE demo_ambito (orden SERIAL, public_office VARCHAR(20), scope VARCHAR(20), scope_code VARCHAR(10))
    ON COMMIT DROP;
INSERT INTO demo_ambito (public_office, scope, scope_code) VALUES ('PRESIDENCIA', 'NACIONAL', 'NACIONAL');
INSERT INTO demo_ambito (public_office, scope, scope_code)
SELECT 'PRESIDENCIA', 'DEPARTAMENTAL', d.department_code
FROM (SELECT DISTINCT department_code FROM demo_municipio_departamento) d
ORDER BY d.department_code;
INSERT INTO demo_ambito (public_office, scope, scope_code)
SELECT o.public_office, 'MUNICIPAL', md.municipality_code
FROM demo_municipio_departamento md
CROSS JOIN (VALUES (1, 'PRESIDENCIA'), (2, 'ALCALDIA')) AS o(orden, public_office)
ORDER BY md.municipality_code, o.orden;

CREATE TEMP TABLE demo_papeleta_ambito ON COMMIT DROP AS
SELECT a.orden, b.id AS ballot_id
FROM demo_ambito a
JOIN demo_ref r ON TRUE
JOIN votaciones.ballot b ON b.election_id = r.election_id
JOIN demo_municipio_departamento md ON md.municipality_code = b.municipality_code
WHERE a.scope = 'NACIONAL'
   OR (a.scope = 'DEPARTAMENTAL' AND md.department_code = a.scope_code)
   OR (a.scope = 'MUNICIPAL' AND b.municipality_code = a.scope_code);

INSERT INTO votaciones.election_result (election_id, public_office, scope, scope_code, blank_votes,
    blank_percentage, total_votes, publication_state, calculated_at, published_at)
SELECT r.election_id, a.public_office, a.scope, a.scope_code, t.blank_votes,
       CASE WHEN t.total_votes = 0 THEN 0 ELSE round(t.blank_votes * 100.0 / t.total_votes, 2) END,
       t.total_votes, 'DEFINITIVO', TIMESTAMPTZ '2027-04-11 17:00:00-06', TIMESTAMPTZ '2027-04-12 09:00:00-06'
FROM demo_ambito a
CROSS JOIN demo_ref r
CROSS JOIN LATERAL (
    SELECT (SELECT count(*) FROM demo_papeleta_ambito pa WHERE pa.orden = a.orden) AS total_votes,
           (SELECT count(*) FROM demo_papeleta_ambito pa
            JOIN votaciones.ballot_selection s ON s.ballot_id = pa.ballot_id
            WHERE pa.orden = a.orden AND s.public_office = a.public_office AND s.is_blank) AS blank_votes
) AS t
ORDER BY a.orden;

INSERT INTO votaciones.election_result_detail (election_result_id, candidacy_id, votes, percentage)
SELECT er.id, ca.id, v.votes,
       CASE WHEN er.total_votes = 0 THEN 0 ELSE round(v.votes * 100.0 / er.total_votes, 2) END
FROM demo_ambito a
JOIN demo_ref r ON TRUE
JOIN votaciones.election_result er ON er.election_id = r.election_id AND er.public_office = a.public_office
    AND er.scope = a.scope AND er.scope_code = a.scope_code
JOIN elections.candidacy ca ON ca.election_id = r.election_id AND ca.state = 'APROBADO'
    AND ca.public_office = a.public_office
    AND (a.public_office = 'PRESIDENCIA' OR ca.municipality_code = a.scope_code)
CROSS JOIN LATERAL (
    SELECT count(*) AS votes
    FROM demo_papeleta_ambito pa
    JOIN votaciones.ballot_selection s ON s.ballot_id = pa.ballot_id
    WHERE pa.orden = a.orden AND s.candidacy_id = ca.id
) AS v
ORDER BY a.orden, ca.municipality_code, ca.id;
