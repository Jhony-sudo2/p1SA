-- Datos de demostracion: SOLO se cargan con el perfil "demo" (application-demo.yaml agrega
-- classpath:db/demo a spring.flyway.locations). Nunca se ejecutan en el perfil por defecto.
--
-- 51 cuentas de ciudadanos (rol USER) con CUI que existen en el servicio RENAP del curso: los 50
-- votantes de la carga de datos minimos (scripts/carga-datos-minimos.py) y un menor de edad que la
-- coleccion usa como caso negativo.
-- Se guarda solo lo que exige users.users: el nombre es ficticio, y la fecha de nacimiento y el
-- municipio los sigue tomando de RENAP el empadronamiento. Elecciones, centros, mesas, partidos,
-- candidaturas, empadronamientos y votos se crean por la API (script de carga y coleccion requests/):
-- requieren archivos en MinIO y consultas a RENAP, y sembrar papeletas iria contra el secreto del voto.
--
-- Contrasena ficticia de demostracion de todas las cuentas: hola123456 (hash BCrypt, factor 10).
-- Correo: ${demo_email_local}+NN@${demo_email_domain}; se configura con DEMO_EMAIL_LOCAL y
-- DEMO_EMAIL_DOMAIN para recibir las notificaciones en un buzon de prueba.
--
-- Migracion repetible e idempotente: no duplica cuentas por CUI ni por correo y no bloquea
-- migraciones versionadas futuras.

INSERT INTO users.users (cui, name, last_name, email, password, created_at, is_active, birth_date, role)
SELECT d.cui, d.name, d.last_name,
       '${demo_email_local}+' || d.suffix || '@${demo_email_domain}',
       '$2a$10$WPQbSuD7WO2k3q7p0NdTC.wr0bUZg1iECpFrCuM9v6yEClLr8cmAy',
       TIMESTAMP '2026-12-01 08:00:00', TRUE, d.birth_date, 'USER'
FROM (VALUES
    ('0010043860905', 'Ciudadano Demo 01', 'Prueba', '01', DATE '1981-07-15'),
    ('0100155920907', 'Ciudadano Demo 02', 'Prueba', '02', DATE '1955-05-01'),
    ('2654136900905', 'Ciudadano Demo 03', 'Prueba', '03', DATE '1981-07-15'),
    ('2731079360907', 'Ciudadano Demo 04', 'Prueba', '04', DATE '1955-05-01'),
    ('2923435510102', 'Ciudadano Demo 05', 'Prueba', '05', DATE '1968-06-08'),
    ('3038849200105', 'Ciudadano Demo 06', 'Prueba', '06', DATE '1955-09-01'),
    ('3577446420102', 'Ciudadano Demo 07', 'Prueba', '07', DATE '1981-07-15'),
    ('3692860110105', 'Ciudadano Demo 08', 'Prueba', '08', DATE '1968-10-08'),
    ('0100292350914', 'Ciudadano Demo 09', 'Prueba', '09', DATE '1994-04-22'),
    ('0100175410908', 'Ciudadano Demo 10', 'Prueba', '10', DATE '2010-10-08'),
    ('3192734120109', 'Ciudadano Demo 11', 'Prueba', '11', DATE '1955-05-01'),
    ('3846745030109', 'Ciudadano Demo 12', 'Prueba', '12', DATE '1968-06-08'),
    ('3231205350110', 'Ciudadano Demo 13', 'Prueba', '13', DATE '1968-10-08'),
    ('3885216260110', 'Ciudadano Demo 14', 'Prueba', '14', DATE '1981-11-15'),
    ('3308147810112', 'Ciudadano Demo 15', 'Prueba', '15', DATE '1994-08-22'),
    ('3962158720112', 'Ciudadano Demo 16', 'Prueba', '16', DATE '1955-09-01'),
    ('3346619040113', 'Ciudadano Demo 17', 'Prueba', '17', DATE '2009-01-01'),
    ('4000629950113', 'Ciudadano Demo 18', 'Prueba', '18', DATE '1968-02-08'),
    ('3423561500115', 'Ciudadano Demo 19', 'Prueba', '19', DATE '1981-11-15'),
    ('4077572410115', 'Ciudadano Demo 20', 'Prueba', '20', DATE '1994-12-22'),
    ('3462032730116', 'Ciudadano Demo 21', 'Prueba', '21', DATE '1994-04-22'),
    ('4116043640116', 'Ciudadano Demo 22', 'Prueba', '22', DATE '1955-05-01'),
    ('3500503960117', 'Ciudadano Demo 23', 'Prueba', '23', DATE '1955-09-01'),
    ('4154514870117', 'Ciudadano Demo 24', 'Prueba', '24', DATE '1968-10-08'),
    ('2884964280101', 'Ciudadano Demo 25', 'Prueba', '25', DATE '1955-01-01'),
    ('3615917650103', 'Ciudadano Demo 26', 'Prueba', '26', DATE '1994-12-22'),
    ('3000377970104', 'Ciudadano Demo 27', 'Prueba', '27', DATE '1994-04-22'),
    ('3077320430106', 'Ciudadano Demo 28', 'Prueba', '28', DATE '1968-02-08'),
    ('3769802570107', 'Ciudadano Demo 29', 'Prueba', '29', DATE '1994-08-22'),
    ('3808273800108', 'Ciudadano Demo 30', 'Prueba', '30', DATE '1955-01-01'),
    ('3269676580111', 'Ciudadano Demo 31', 'Prueba', '31', DATE '1981-03-15'),
    ('4039101180114', 'Ciudadano Demo 32', 'Prueba', '32', DATE '1981-07-15'),
    ('4346871020201', 'Ciudadano Demo 33', 'Prueba', '33', DATE '1981-11-15'),
    ('4385342250202', 'Ciudadano Demo 34', 'Prueba', '34', DATE '1994-04-22'),
    ('4423813480203', 'Ciudadano Demo 35', 'Prueba', '35', DATE '1955-09-01'),
    ('4231457330206', 'Ciudadano Demo 36', 'Prueba', '36', DATE '1994-08-22'),
    ('4308399790208', 'Ciudadano Demo 37', 'Prueba', '37', DATE '1968-06-08'),
    ('4654640860301', 'Ciudadano Demo 38', 'Prueba', '38', DATE '1981-03-15'),
    ('4693112090302', 'Ciudadano Demo 39', 'Prueba', '39', DATE '1994-08-22'),
    ('4500755940313', 'Ciudadano Demo 40', 'Prueba', '40', DATE '1981-07-15'),
    ('4577698400315', 'Ciudadano Demo 41', 'Prueba', '41', DATE '1955-05-01'),
    ('4616169630316', 'Ciudadano Demo 42', 'Prueba', '42', DATE '1968-10-08'),
    ('4770054550404', 'Ciudadano Demo 43', 'Prueba', '43', DATE '1968-06-08'),
    ('4846997010406', 'Ciudadano Demo 44', 'Prueba', '44', DATE '1994-04-22'),
    ('4885468240407', 'Ciudadano Demo 45', 'Prueba', '45', DATE '1955-09-01'),
    ('4923939470408', 'Ciudadano Demo 46', 'Prueba', '46', DATE '1968-02-08'),
    ('4962410700409', 'Ciudadano Demo 47', 'Prueba', '47', DATE '1981-07-15'),
    ('5039353160507', 'Ciudadano Demo 48', 'Prueba', '48', DATE '1955-05-01'),
    ('5116295620509', 'Ciudadano Demo 49', 'Prueba', '49', DATE '1981-03-15'),
    ('5154766850510', 'Ciudadano Demo 50', 'Prueba', '50', DATE '1994-08-22'),
    ('5193238080511', 'Ciudadano Demo 51', 'Prueba', '51', DATE '1955-01-01')
) AS d(cui, name, last_name, suffix, birth_date)
WHERE NOT EXISTS (SELECT 1 FROM users.users u WHERE u.cui = d.cui)
  AND NOT EXISTS (SELECT 1 FROM users.users u
                  WHERE u.email = '${demo_email_local}+' || d.suffix || '@${demo_email_domain}');
