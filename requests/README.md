# Coleccion de peticiones HTTP

Los archivos `.http` se ejecutan con la extension REST Client de VS Code. La base URL incluye el
context path `/api`. Cada titulo indica el codigo HTTP esperado (`-> 201`, `-> 409`...). Los tokens y
los IDs se capturan con `# @name`: no hay que copiar valores a mano. Todas las fechas viajan en el
request (`evaluationDate`, `registrationDate`, `publicationDate`), asi que los flujos funcionan en
cualquier dia real.

## Preparacion

1. Arranca la aplicacion con Docker Compose usando una base de datos sin otra eleccion sin publicar
   (el sistema admite una sola a la vez). Compose arranca con `SPRING_PROFILES_ACTIVE=demo`, que
   precarga las cuentas de los ciudadanos de prueba y la eleccion `ELEC-CARGA-2027` con los datos
   minimos. Esa eleccion queda PUBLICADA y no interfiere (ver "Perfil de demostración").
2. En `.env` activa `INITIAL_USERS_ENABLED=true` y define admin y revisores (`INITIAL_*`).
3. En cada archivo ajusta las variables de credenciales a tu `.env`: `@adminCui`, `@adminPassword`,
   `@reviewerCui` y `@reviewerPassword` (marcada `CAMBIAR_POR_...`).
4. Para la demostracion de fallos de RENAP, reemplaza `@renapFailureCui` y `@renapTimeoutCui` por los
   CUI reservados que entrega el curso. El tiempo maximo de espera es `RENAP_READ_TIMEOUT` (8 s).
5. RENAP puede presentar fallos o demoras aleatorias y limita la frecuencia de consultas (su 429 se
   informa como 503 con `Retry-After`). Si una solicitud que consulta RENAP responde 503 o 504, espera
   unos segundos y vuelve a ejecutarla.

## Ciudadanos de prueba

Son CUI del servicio RENAP del curso (`citizens.txt`, verificados contra RENAP). El municipio de
residencia que devuelve RENAP decide la mesa asignada. Con el perfil demo sus cuentas ya existen con la
contrasena ficticia `hola123456`; sin el perfil, la seccion 1 del archivo principal las registra.

Archivo principal (`00-flujo-completo-demostracion.http`):

| Variable | Municipio RENAP | Uso |
|---|---|---|
| `v1Cui`, `v3Cui` | 0905 (depto 09) | V1 representante del partido A; ambos votan |
| `v2Cui`, `v4Cui` | 0907 (depto 09) | Votantes |
| `v5Cui`, `v7Cui` | 0102 (depto 01) | V5 representante del partido B; ambos votan |
| `v6Cui`, `v8Cui` | 0105 (depto 01) | V6 representante de C (rechazado) y D; V8 se empadrona y no vota |
| `noTableCui` | 0914 | Sin centro en su municipio: empadronamiento rechazado |
| `minorCui` | 0908 | Menor de edad el dia de la eleccion: empadronamiento y candidatura rechazados |
| `disabledCui` | 0906 | Inhabilitado en RENAP: registro y candidatura rechazados |
| `cand00Cui`...`cand15Cui` | otros | Candidatos (3 presidencias y 12 alcaldias aprobadas) |

Archivos por modulo (`flujo-*.http`): X `0010043860905` (0905) representante y votante, Y
`0100292350914` (0914) candidato a alcalde y caso "sin mesa", Z `0100155920907` (0907) candidato
presidencial. Los centros se crean en 0905, donde vive X.

## Archivo principal: flujo completo

`00-flujo-completo-demostracion.http` recorre todo el sistema en orden en un solo archivo
(223 solicitudes, con casos positivos y negativos). Usa 2 departamentos (01 y 09), 4 municipios
(0102, 0105, 0905, 0907) con 5 centros y 9 mesas, 4 partidos (A, B y D aprobados; C rechazado) y 15
candidaturas aprobadas. Al final hay 8 empadronados y 7 papeletas; la cabecera del archivo documenta
el resultado esperado (presidencia nacional: A 3, B 2, D 1 y 1 voto en blanco; participacion 87.50 %).

Secciones:

1. Usuarios: login de cuentas precargadas, autorregistro con RENAP, perfil y errores de RENAP.
2. Autorizacion: 401 sin token o con token invalido y 403 por rol.
3. Eleccion: crear y ajustar el calendario; una sola eleccion sin publicar.
4. Infraestructura: centros y mesas, actualizacion, eliminacion y validaciones.
5. Partidos: aprobacion directa, observacion -> correccion -> aprobacion, rechazo, nueva solicitud
   tras el rechazo, unicidad, plazos, formato de archivos, archivos publicos y privados.
6. Candidaturas: presidencia y alcaldia; aprobacion directa, rechazo, observacion y correccion;
   representante como candidato, una candidatura por ciudadano y cargo, municipio sin centro y plazo.
7. Programacion: condiciones de CONFIGURACION -> PROGRAMADA y estructura congelada.
8. Empadronamiento: asignacion de mesa, duplicado, sin mesa en el municipio, plazo y padron.
9. Jornada: papeleta, voto valido, voto en blanco, voto incompleto, horario, doble voto y participacion.
10. Cierre y escrutinio automatico.
11. Resultados preliminares nacionales, departamentales y municipales.
12. Resultados definitivos en JSON y PDF (por `Accept` y por `format`); PUBLICADA es un estado final.
13. Bitacora de notificaciones (PENDIENTE, ENVIADA y FALLIDA).

## Archivos por modulo

Cubren los mismos endpoints de forma independiente. Si los usas para una ejecucion completa, respeta
este orden (cada archivo hace su propio login):

| Orden | Archivo y pasos | Estado de la eleccion |
|---|---|---|
| 1 | `flujo-usuarios.http` (todo) | - |
| 2 | `flujo-autorizacion.http` (1-8) | - |
| 3 | `flujo-elecciones.http` (0A-4 y negativos N1-N4) | CONFIGURACION |
| 4 | `flujo-infraestructura-electoral.http` (0-10 y N1-N4) | CONFIGURACION |
| 5 | `flujo-partidos-candidaturas.http` (una alternativa por solicitud) | CONFIGURACION |
| 6 | `flujo-elecciones.http` (5N, 5, 6N) e infraestructura N5 | -> PROGRAMADA |
| 7 | `flujo-empadronamiento-votacion.http` (0A-5N.3) | PROGRAMADA |
| 8 | `flujo-elecciones.http` (7N, 7) | -> ABIERTA |
| 9 | `flujo-empadronamiento-votacion.http` (6-14N) | ABIERTA |
| 10 | `flujo-elecciones.http` (8N, 8, 9N) | -> CERRADA |
| 11 | `flujo-resultados-notificaciones-archivos.http` (0A-5N) | CERRADA |
| 12 | `flujo-elecciones.http` (9, 10N) | -> PUBLICADA |
| 13 | `flujo-resultados-notificaciones-archivos.http` (6-21N) | PUBLICADA |

En `flujo-partidos-candidaturas.http` una solicitud `PENDIENTE` puede aprobarse directamente (pasos 3A, 5 y 7A); la correccion (3B y 7B) solo aplica cuando el revisor la marca con `OBSERVAR`, y `RECHAZAR` (7C) es un estado final. Ejecuta una sola alternativa por solicitud. El representante debe iniciar sesion como ciudadano (`ROLE_USER`); los IDs de partido y candidaturas se capturan automaticamente con `# @name`. Las solicitudes de correccion requieren que un revisor haya marcado antes la solicitud como `OBSERVAR`. Las solicitudes DELETE se incluyen para mantenimiento y requieren que no existan dependencias activas.

## Perfil de demostración

Con `SPRING_PROFILES_ACTIVE=demo`, Flyway agrega `classpath:db/demo` y ejecuta la migracion repetible
`R__demo_citizen_accounts.sql`: 51 cuentas de ciudadano (rol USER) con CUI validos en RENAP y la
contrasena ficticia `hola123456` guardada como hash BCrypt. El correo es `<local>+NN@<dominio>`, que se
configura con `DEMO_EMAIL_LOCAL` y `DEMO_EMAIL_DOMAIN` (por defecto `ciudadano.demo@example.com`) para
recibir las notificaciones en un buzon de prueba. Es idempotente: no duplica cuentas por CUI ni por
correo.

Al terminar el arranque, `DemoElectionDataLoader` carga los datos minimos del enunciado (50
empadronados, 30 papeletas, 6+ centros, 12+ mesas, y solicitudes pendientes, observadas y rechazadas)
en la eleccion `ELEC-CARGA-2027`, que queda PUBLICADA:
- Los carga desde `src/main/resources/demo/eleccion-datos-minimos.sql`, en una transaccion y solo si
  la eleccion no existe.
- Sube a Silo los archivos de ejemplo de partidos y candidaturas.
- Necesita las cuentas de admin y revisor de las variables `INITIAL_*`. Sin ellas no carga la
  eleccion y lo avisa en el log.
- Las papeletas no guardan al votante y se insertan en orden aleatorio, igual que por la API.

En el perfil por defecto no se carga ningun dato de demostracion.

## Resultados definitivos en PDF

`GET /v1/elections/{id}/results/final` responde JSON o PDF según el encabezado `Accept`
(`application/json` o `application/pdf`). El parámetro `format=JSON|PDF` se mantiene por compatibilidad
y tiene prioridad sobre `Accept`.
