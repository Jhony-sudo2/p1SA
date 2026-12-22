# Sistema electoral modular

Backend REST de una simulación electoral (Proyecto 1, Software Avanzado, diciembre 2026).

- **Arquitectura:** monolito modular con Vertical Slice Architecture y Request-Endpoint-Response.
- **Persistencia:** PostgreSQL y Flyway.
- **Seguridad:** JWT.
- **Integraciones reales:** RENAP simulado, correo SMTP y almacenamiento de objetos S3 (Silo).

**Documentación:** el [manual técnico](docs/manual-tecnico.md) reúne arquitectura, C4, modelo físico,
ADR, estrategia RENAP y privacidad del voto.

## Requisitos

- Docker y Docker Compose.
- Para compilar y probar fuera de Docker: JDK 21 (el Maven Wrapper descarga Maven).
- Credenciales de RENAP entregadas por el curso, y una cuenta de Gmail con contraseña de aplicación
  para el correo.

## Arranque con Docker Compose

1. Copia `.env.example` a `.env` y completa los valores. Nunca subas `.env` a Git.
   - Base de datos (`DB_*`) y clave JWT (`JWT_SECRET_KEY`: Base64 de al menos 32 bytes aleatorios).
   - RENAP (`RENAP_CLIENT_ID`, `RENAP_CLIENT_SECRET`) y correo (`SMTP_USERNAME`, `SMTP_PASSWORD`).
   - Silo (`MINIO_ROOT_USER`, `MINIO_ROOT_PASSWORD`, buckets).
   - Cuentas operativas: `INITIAL_USERS_ENABLED=true` y las variables `INITIAL_ADMIN_*` e
     `INITIAL_REVIEWER_*`. Se crean una sola vez al arrancar, y un arranque posterior no
     sobrescribe contraseñas.
   - Datos de demostración (opcional): `SPRING_PROFILES_ACTIVE=demo`, `DEMO_EMAIL_LOCAL` y
     `DEMO_EMAIL_DOMAIN`.
2. Inicia el sistema:

   ```powershell
   docker compose up -d --build
   ```

| Servicio | URL |
|---|---|
| API | `http://localhost:8080/api` |
| Swagger UI | `http://localhost:8080/api/swagger-ui.html` |
| OpenAPI | `http://localhost:8080/api/v3/api-docs` |
| Consola de Silo | `http://localhost:9001` |

- **Persistencia:** PostgreSQL usa el volumen `postgres-data` y Silo el volumen
  `object-storage-data`.
- **Migraciones:** Flyway migra el esquema al arrancar.
- **Fallos de correo:** si el SMTP falla, la notificación queda como `FALLIDA` y el trámite no se
  revierte.

## Imagen en Docker Hub

Construir, etiquetar y publicar (requiere `docker login`; las credenciales de Docker Hub no están en
el repositorio):

```powershell
docker compose build app
docker tag elecciones-api:local <usuario>/elecciones-api:1.0.0
docker push <usuario>/elecciones-api:1.0.0
```

Arrancar desde la imagen publicada, sin compilar:

```powershell
# en .env: APP_IMAGE=<usuario>/elecciones-api:1.0.0
docker compose pull app
docker compose up -d --no-build
```

## Perfil de demostración

Con `SPRING_PROFILES_ACTIVE=demo`, Flyway agrega `db/demo` y carga 51 cuentas de ciudadano con CUI
del RENAP del curso y la contraseña ficticia `hola123456`. El perfil por defecto no carga datos de
demostración. Elección, centros, mesas, partidos, candidaturas, empadronamientos y votos se crean por
la API, con el script de carga y con la colección. Detalle en [requests/README.md](requests/README.md#perfil-de-demostración).

## Datos ficticios mínimos

Con la aplicación arrancada con `SPRING_PROFILES_ACTIVE=demo` (sobre una base sin elección en curso):

```powershell
python scripts/carga-datos-minimos.py            # opcional: --base-url http://localhost:8080/api
```

Carga por la API la elección `ELEC-CARGA-2027` completa, cerrada, escrutada y publicada:
- 3 partidos aprobados, y solicitudes pendientes, observadas y rechazadas;
- 39 centros y 39 mesas en 39 municipios de 6 departamentos;
- 50 empadronados y 30 papeletas.

Requiere Python 3.9 o superior y tarda alrededor de 1 a 2 minutos, porque reintenta los fallos
temporales de RENAP. Toma las credenciales de administrador y revisor de `.env`. Envía cerca de 100
correos (revisiones y empadronamientos) a `<DEMO_EMAIL_LOCAL>+NN@<DEMO_EMAIL_DOMAIN>`. Tabla
completa en el [manual técnico](docs/manual-tecnico.md#datos-ficticios).

## Colección de peticiones

- **Herramienta:** extensión **REST Client** de VS Code (archivos `.http` en [`requests/`](requests/)).
- **Orden de ejecución:**
  1. `requests/00-flujo-completo-demostracion.http`: flujo completo de arriba hacia abajo, con casos
     positivos y negativos.
  2. Como alternativa, los archivos `flujo-*.http` por módulo, en el orden de la tabla de
     [requests/README.md](requests/README.md#archivos-por-modulo).
- **Variables:** cada archivo hace su propio login y captura tokens e ids con `# @name`. Las variables
  no contienen secretos; solo hay que ajustar `@reviewerPassword` (y las credenciales del
  administrador si difieren) a tu `.env`, y poner los CUI reservados de RENAP que entrega el curso.
- **Base de datos:** el sistema admite una sola elección sin publicar, así que el flujo completo debe
  ejecutarse sobre una base sin otra elección en curso.

## Pruebas

```powershell
.\mvnw.cmd test            # unitarias y de API + reporte JaCoCo
.\mvnw.cmd clean verify    # además, integración con Testcontainers y verificación de cobertura (≥ 50 %)
```

- Las pruebas de integración requieren Docker.
- El reporte queda en `target/site/jacoco/index.html`.
- Resultados y alcance de la cobertura: [docs/pruebas.md](docs/pruebas.md).

## Almacenamiento de archivos

`STORAGE_PROVIDER=minio` (el valor de Compose) usa Silo mediante la API S3, con un bucket privado y
otro público.

- `GET /api/files?fileId=…` solo entrega logotipos y fotografías aprobados.
- `GET /api/v1/files?fileId=…` exige JWT. El representante accede a sus documentos; revisores y
  administradores, a cualquiera.
- Existe un adaptador de carpeta local (`STORAGE_PROVIDER=local`) como alternativa autorizada; la
  justificación está en el [ADR-0002](docs/adr/0002-integraciones-externas.md).

## Documentación

| Documento | Contenido |
|---|---|
| [Manual técnico](docs/manual-tecnico.md) | Índice, tecnologías, módulos, seguridad, configuración y datos ficticios |
| [Arquitectura](docs/architecture.md) | Diagrama de arquitectura, C4 de contexto y contenedores, despliegue, secuencias y estados |
| [Modelo físico](docs/data-model.md) | Tablas, columnas, claves y restricciones |
| [ADR-0001](docs/adr/0001-monolito-modular.md) | Límites del monolito modular |
| [ADR-0002](docs/adr/0002-integraciones-externas.md) | Selección de servicios externos |
| [Estrategia RENAP](docs/estrategia-renap.md) | Estrategia, duplicados, vigencia, errores y datos personales |
| [Consistencia y privacidad del voto](docs/consistencia-privacidad-voto.md) | Una papeleta por ciudadano y secreto del voto |
| [Pruebas](docs/pruebas.md) | Unitarias, API, integración y cobertura |
| [API de elecciones](docs/modulo-elecciones-api.md) | Endpoints, roles y reglas del módulo de elecciones |
| [Evidencias](docs/evidencias/README.md) | Lista de capturas de integraciones y entrega |
