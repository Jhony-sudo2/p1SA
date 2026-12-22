# Manual técnico: sistema electoral (Proyecto 1, Software Avanzado, diciembre 2026)

Backend REST de una simulación electoral: registro de ciudadanos validado con RENAP, partidos y
candidaturas con flujo de revisión, centros y mesas, empadronamiento, voto secreto, escrutinio y
publicación de resultados en JSON y PDF.

## Tecnologías

| Aspecto | Elección |
|---|---|
| Lenguaje y framework | Java 21, Spring Boot 4.2.0, Spring MVC, Maven Wrapper. El curso toma Java 25 LTS como referencia, "sujeto a la combinación validada por el docente"; la imagen Docker usa Temurin 21. |
| API | REST bajo `/api`, OpenAPI y Swagger UI (`/api/swagger-ui.html`), errores en Problem Details (RFC 9457) |
| Arquitectura | Monolito modular; Vertical Slice Architecture y Request-Endpoint-Response dentro de cada módulo; puertos y adaptadores |
| Persistencia | PostgreSQL 16, Flyway (V1 a V7), Spring Data JPA con `ddl-auto: validate`, consultas parametrizadas; un esquema por módulo |
| Seguridad | JWT Bearer (HS256, 1 h), autorización por rol (`@RequireRole`) y por recurso, contraseñas con BCrypt |
| Integraciones | RENAP simulado (OAuth2 client credentials), correo por SMTP de Gmail, archivos en Silo (S3, compatible con MinIO) |
| Pruebas | JUnit 5, Mockito, AssertJ, MockMvc, Testcontainers (PostgreSQL + Flyway), JaCoCo |
| Logs | SLF4J/Logback en texto legible; no se registran CUI, contraseñas, tokens ni selecciones de voto |
| Despliegue | Dockerfile multietapa (usuario sin privilegios), Docker Compose con volúmenes persistentes, imagen versionada en Docker Hub |

## Módulos

| Módulo | Responsabilidad | Esquema |
|---|---|---|
| `users` | Autorregistro validado con RENAP, login y perfil | `users` |
| `elections` | Elecciones y calendario, transiciones, centros y mesas, partidos, candidaturas, revisión e historial, catálogo público | `elections` |
| `votaciones` | Empadronamiento, papeleta, voto, participación, escrutinio, resultados preliminares y definitivos, PDF | `votaciones` |
| `territories` | Catálogo local de departamentos y municipios sincronizado con RENAP | `territories` |
| `notifications` | Plantillas, envío SMTP y bitácora de notificaciones | `notifications` |
| `integrations` | Adaptador técnico de RENAP (`IRenap`), compartido por users, elections, votaciones y territories. El almacenamiento de objetos es un adaptador de `elections` (`IFileStorage`) | (sin tablas) |
| `shared` | Seguridad JWT, roles, manejo global de errores, configuración y semilla de cuentas operativas | (sin tablas) |

Las reglas entre módulos (API pública, sin repositorios ajenos, dependencias acíclicas) están en el
[ADR-0001](adr/0001-monolito-modular.md).

## Seguridad

- **Autenticación:** `POST /api/v1/login` con CUI y contraseña devuelve un JWT firmado con
  `JWT_SECRET_KEY`. `HeaderAuthInterceptor` lo valida en `/api/v1/**`, salvo en las consultas
  públicas.
- **Errores de acceso:** sin token o con un token inválido se responde 401 con Problem Details y
  `WWW-Authenticate: Bearer`. Un rol insuficiente responde 403.
- **Roles:**
  - `ROLE_ADMIN`: elecciones, centros, mesas, transiciones, publicación, padrón y bitácora.
  - `ROLE_REVIEWER`: revisión de partidos y candidaturas (también la puede hacer el administrador).
  - `ROLE_USER`: ciudadano y representante.
- **Autorización por recurso:** solo el representante corrige su partido o candidatura y descarga sus
  documentos privados. El ciudadano solo consulta su propio empadronamiento y su papeleta.
- **Cuentas operativas:** el administrador y los dos revisores se crean al arrancar a partir de las
  variables `INITIAL_*`, con contraseñas en BCrypt. Ningún secreto está en Git: `.env` está ignorado
  y `.env.example` solo enumera las variables.

## Configuración por ambiente

Toda la configuración se lee de variables de entorno (lista completa en `.env.example`):

| Grupo | Variables |
|---|---|
| Base de datos | `DB_URL`, `DB_USERNAME`, `DB_PASSWORD` |
| JWT | `JWT_SECRET_KEY` (Base64 de al menos 32 bytes) |
| RENAP | `RENAP_CLIENT_ID`, `RENAP_CLIENT_SECRET`, `RENAP_READ_TIMEOUT` (por defecto 8 s; conexión: 3 s) |
| Correo | `SMTP_USERNAME`, `SMTP_PASSWORD` (contraseña de aplicación de Gmail) |
| Archivos | `STORAGE_PROVIDER` (`minio`), `MINIO_ENDPOINT`, `MINIO_ROOT_USER`, `MINIO_ROOT_PASSWORD`, `MINIO_PUBLIC_BUCKET`, `MINIO_PRIVATE_BUCKET` |
| Cuentas iniciales | `INITIAL_USERS_ENABLED`, `INITIAL_ADMIN_*`, `INITIAL_REVIEWER_1_*`, `INITIAL_REVIEWER_2_*` |
| Perfil de demostración | `SPRING_PROFILES_ACTIVE=demo`, `DEMO_EMAIL_LOCAL`, `DEMO_EMAIL_DOMAIN` |

## Fechas de evaluación

Por requisito de calificación, toda regla temporal se evalúa con la fecha que viaja en el request
(`evaluationDate`, `registrationDate`, `publicationDate`), no con el reloj del servidor. Así los
plazos, la jornada y las transiciones pueden demostrarse cualquier día.

## Datos ficticios

Los datos mínimos se cargan **solos al arrancar** con el perfil `demo` (`SPRING_PROFILES_ACTIVE=demo`,
el valor por defecto de `compose.yaml`). No hay que ejecutar ningún script:

1. **Cuentas.** Flyway carga `db/demo/R__demo_citizen_accounts.sql`: 51 cuentas de ciudadano con la
   contraseña ficticia `hola123456`. Usan CUI del RENAP del curso porque el empadronamiento y las
   candidaturas consultan RENAP en línea.
2. **Datos electorales.** Al terminar el arranque, `DemoElectionDataLoader`
   (`shared/configs`) ejecuta `src/main/resources/demo/eleccion-datos-minimos.sql` en una sola
   transacción y crea la elección `ELEC-CARGA-2027` completa y PUBLICADA. Antes sube a Silo los
   archivos de ejemplo (`demo/archivos/`), y el SQL los referencia. No corre en Flyway porque necesita
   que ya existan el administrador y el revisor (`INITIAL_USERS_ENABLED=true`), que figuran como
   autores de los cambios de estado y las revisiones, y porque los archivos van a Silo.
   - Solo carga si la elección no existe. Al reiniciar no duplica nada, y una elección propia sin
     publicar no estorba, porque esta queda PUBLICADA.
   - Si falta el administrador o el revisor, o algo falla, no guarda nada, lo registra en el log y la
     aplicación sigue arrancando.
   - Reproduce exactamente el flujo de la API: los mismos CUI validados en RENAP, los mismos estados
     y fechas, cada empadronado en la mesa de su municipio de residencia, papeletas anónimas y
     resultados DEFINITIVO calculados como `CloseAndTallyUseCase`.
   - Los datos se cargan directamente, así que no se envían correos.

| Dato | Mínimo del enunciado | Carga (`ELEC-CARGA-2027`) |
|---|---|---|
| Partidos aprobados | 3 | 3 |
| Departamentos con centros | 2 | 6 |
| Municipios con centros | 3 | 39 |
| Centros | 6 | 39 |
| Mesas | 12 | 39 |
| Cuentas de ciudadanos registradas | 50 | 51 |
| Empadronados | 50 | 50 |
| Papeletas aceptadas | 30 | 30 |
| Solicitudes pendientes, observadas y rechazadas | Sí | Partidos: 1 PENDIENTE, 1 OBSERVADO, 1 RECHAZADO. Candidaturas: 1 PENDIENTE, 1 OBSERVADA, 1 RECHAZADA |

Además hay 42 candidaturas aprobadas: 3 presidencias y una alcaldía por cada municipio con centro.
Hay 39 municipios con centro porque las 50 personas aptas del listado de RENAP están repartidas, con
1 o 2 por municipio, y el empadronamiento asigna la mesa según el municipio de residencia.

**Verificado** el 2026-12-21:
- La prueba `DemoElectionDataLoaderIT` arranca la aplicación con el perfil `demo` sobre un PostgreSQL
  nuevo y comprueba los mínimos de la tabla.
- Consulta por la API los resultados definitivos (30 papeletas, 3 en blanco) y la participación
  (50 empadronados, 30 votantes).
- Comprueba que se descarga el logo público de un partido aprobado y que reiniciar no duplica datos.

**Orden:**
1. Arranca con `docker compose up -d --build` (perfil `demo`), o con `.\mvnw.cmd spring-boot:run`
   y `SPRING_PROFILES_ACTIVE=demo` en `.env`.
2. Ejecuta la colección.
