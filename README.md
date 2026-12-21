# Sistema electoral modular

Backend REST para una simulación electoral. Está organizado como monolito modular con VSA y Request–Endpoint–Response, PostgreSQL/Flyway, JWT y adaptadores para RENAP, correo y almacenamiento de objetos.

## Arranque con Docker

1. Copia `.env.example` a `.env` y reemplaza los valores de ejemplo por credenciales locales.
2. Configura las credenciales de PostgreSQL, la clave JWT Base64, Silo y las credenciales entregadas para RENAP.
3. Para precargar las cuentas operativas, completa las variables `INITIAL_ADMIN_*` y `INITIAL_REVIEWER_*` y cambia `INITIAL_USERS_ENABLED=true`. El seeder crea el administrador y dos revisores una sola vez; un arranque posterior no sobrescribe contraseñas ni datos.
4. Inicia el sistema:

```powershell
docker compose up --build
```

La API queda en `http://localhost:8080/api`; Swagger UI está en `http://localhost:8080/api/swagger-ui.html`. PostgreSQL persiste en `postgres-data`; Silo persiste objetos en `object-storage-data`. Si eliges `STORAGE_PROVIDER=local`, Compose persiste la carpeta de archivos en `local-file-data`. La consola S3-compatible está en `http://localhost:9001`.

SMTP puede configurarse con `SMTP_USERNAME` y `SMTP_PASSWORD`. Si se dejan vacíos, el intento se guarda como `FALLIDA`; las operaciones electorales confirmadas no se revierten.

## Configuración de archivos

`STORAGE_PROVIDER=minio` es la opción normal. El backend usa la API S3 de MinIO contra el servicio Silo de Compose, con buckets separados para archivos públicos y privados. El endpoint público `/api/files?fileId=...` solo entrega objetos aprobados. `/api/v1/files?fileId=...` requiere JWT y permite documentos propios al representante y cualquier trámite a revisores/administradores.

El ingeniero del curso confirmó que también puede aceptarse una carpeta local si se justifica. Para esa demostración, configura `STORAGE_PROVIDER=local` y `STORAGE_DIRECTORY=./uploads`; Compose guarda esos archivos en el volumen `local-file-data`. Mantén su contenido fuera de Git y respáldalo. La decisión y comparación de alternativas están en [ADR-0002](docs/adr/0002-integraciones-externas.md).

## Pruebas

Pruebas unitarias y reporte JaCoCo:

```powershell
.\mvnw.cmd -Dtest="*Test" test
```

Pruebas de integración PostgreSQL/Flyway con Testcontainers:

```powershell
.\mvnw.cmd clean verify
```

Las pruebas de integración requieren Docker activo. El reporte JaCoCo está en `target/site/jacoco/index.html`.

## Colección de peticiones

Los archivos `.http` organizados por flujo están en [`requests/`](requests/README.md). Incluyen usuarios, autenticación/autorización, elecciones, infraestructura electoral, partidos y candidaturas, empadronamiento, votación, resultados, notificaciones y archivos. La guía explica el orden sugerido y cómo completar tokens e IDs desde las respuestas.

## Publicar la imagen

La imagen local se construye como `elecciones-api:local`. Para publicarla, inicia sesión en Docker Hub, etiqueta con tu usuario y versión y publica explícitamente:

```powershell
docker tag elecciones-api:local <usuario-dockerhub>/elecciones-api:<version>
docker push <usuario-dockerhub>/elecciones-api:<version>
```

No se incluyen credenciales de Docker Hub en el repositorio.

## Documentación técnica

- [Arquitectura C4 y límites modulares](docs/architecture.md)
- [Modelo físico y restricciones](docs/data-model.md)
- [ADR de límites modulares](docs/adr/0001-monolito-modular.md)
- [ADR de integraciones](docs/adr/0002-integraciones-externas.md)
- [Estrategia RENAP y privacidad del voto](docs/integracion-renap-y-privacidad-voto.md)
- [API de Elecciones](docs/modulo-elecciones-api.md)
- [Pruebas y cobertura](docs/pruebas-unitarias.md)
- [Catálogo de casos de uso](casos_de_uso_sistema_electoral.md)
- [Esquema final de base de datos](estructura_final_bd_monolito_modular.md)
