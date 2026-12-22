# ADR-0002: selección de servicios externos

- **Estado:** aceptado para la simulación académica
- **Fecha:** 2026-12-20, revisado el 2026-12-21

## Contexto

El enunciado exige integrar, fuera del backend:

- la API RENAP simulada del docente;
- un servicio de **correo**, para notificar revisiones y empadronamientos a direcciones de prueba;
- un servicio de **archivos**, para logotipos, fotografías y documentos. No pueden guardarse en el
  disco del backend, y en la base de datos solo van referencias y metadatos.

No se aceptan sustitutos en consola ni respuestas simuladas dentro de la aplicación. Se permiten
servicios locales en contenedores o proveedores administrados. Cada selección debe compararse con al
menos dos alternativas.

**Criterios:**
1. Cumple el requisito de forma verificable en la demostración.
2. No tiene costo ni exige contratar servicios.
3. Es reproducible con Docker Compose.
4. Mantiene los secretos fuera de Git.
5. Separa el acceso público del privado.
6. Tiene un costo de operación razonable para una persona.

## 1. Correo electrónico

| Alternativa | Ventajas | Desventajas |
|---|---|---|
| **SMTP de Gmail** con contraseña de aplicación | Entrega real a buzones de prueba, que se ven durante la demostración. Gratuito. Protocolo estándar, soportado por `spring-boot-starter-mail` | Cuotas diarias. Depende de una cuenta y de credenciales externas. Requiere TLS (587) |
| Mailpit en contenedor | Bandeja local inspeccionable sin enviar correo real. Sin credenciales | No entrega fuera del entorno local, así que la demostración no muestra el correo en un buzón real |
| API transaccional administrada (SendGrid, Mailgun) | Entregabilidad, métricas y webhooks | Registro, verificación de dominio o remitente y un SDK o API propia. Más acoplamiento para el alcance del curso |

**Decisión:** usar el SMTP de Gmail (`smtp.gmail.com:587`, STARTTLS obligatorio) con
`SMTP_USERNAME` y `SMTP_PASSWORD` desde el ambiente.

- **Interfaz:** el envío está aislado detrás de `IEmailSender`, implementado por `SmtpEmailSender`.
  Cambiar a Mailpit o a otro proveedor solo requiere otra configuración SMTP u otro adaptador.
- **Bitácora:** cada notificación se registra primero en estado `PENDIENTE`. Después del intento pasa
  a `ENVIADA` o `FALLIDA`, con el número de intentos, la fecha y un resumen del fallo sin datos
  sensibles.
- **Sin rollback:** el envío ocurre después del commit del trámite, así que un fallo no revierte
  trámites confirmados.
- **Reintentos:** no se implementan (el enunciado los deja opcionales). Cada notificación tiene un
  solo intento.

## 2. Gestión de archivos

| Alternativa | Ventajas | Desventajas |
|---|---|---|
| Carpeta local del backend | Sin servicio adicional | Contradice el requisito de no guardar archivos en el disco del backend. Acopla archivos y despliegue. El acceso privado depende solo del código |
| Almacenamiento S3 administrado (AWS S3, GCS) | Servicio gestionado, políticas de acceso y durabilidad | Cuenta, posibles costos y credenciales de nube. La demostración depende de internet |
| **Silo en Docker** (servidor de objetos compatible con MinIO y S3) | Servicio separado del backend con API S3 estándar. Gratuito y reproducible con Compose. Volumen persistente. Consola web para mostrar los objetos | Hay que operar y respaldar el contenedor. Es un fork comunitario, no el producto oficial de MinIO |

**Decisión:** usar Silo (`pgsty/silo`, versión fijada en `compose.yaml`) mediante el SDK de MinIO
para Java (`STORAGE_PROVIDER=minio`).

- **Buckets:** uno privado para todos los documentos y archivos en revisión, y uno público para los
  logotipos y fotografías de solicitudes aprobadas (se copian al aprobar).
- **Base de datos:** solo guarda el identificador del objeto (`logo_file_id`, `photo_file_id`,
  `documentation_file_id`, `legal_document_file_id`).
- **Validación al cargar:**
  - Imágenes PNG o JPEG de hasta 2 MB, comprobando la firma del archivo y no solo el `Content-Type`.
  - Documentos PDF de hasta 5 MB.
  - El tamaño máximo de un request multipart es 12 MB.
- **Descarga pública:** `GET /api/files?fileId=…` solo entrega objetos del bucket público.
- **Descarga autorizada:** `GET /api/v1/files?fileId=…` exige JWT. El representante solo accede a los
  archivos de sus propias solicitudes; el revisor y el administrador, a cualquiera. Los documentos
  privados nunca son públicos.
- **Interfaz:** el almacenamiento está aislado detrás de `IFileStorage` (`MinioFileStorageAdapter`).
- **Alternativa de carpeta local:** existe `LocalFileStorageAdapter` (`STORAGE_PROVIDER=local`),
  autorizado por el ingeniero del curso solo como alternativa justificada. No es la configuración de
  la demostración.

**Disponibilidad:** según el estado publicado del proyecto, la distribución comunitaria de MinIO dejó
de publicar imágenes reproducibles. Por eso se fija una imagen de Silo compatible. Fuentes:
[estado del proyecto Silo](https://github.com/pgsty/silo) y
[MinIO Java SDK](https://docs.min.io/aistor/developers/sdk/java/).

## 3. RENAP simulado

El proveedor no se elige (lo entrega el docente). Lo que se decide es la **estrategia de integración**:
consulta bajo demanda para ciudadanos y sincronización programada para los catálogos territoriales.
La comparación de alternativas está en [estrategia-renap.md](../estrategia-renap.md).

- **Autenticación:** OAuth2 client credentials (`client_secret_basic`, alcances `citizens:read` y
  `territories:read`) mediante `spring-boot-starter-oauth2-client`.
- **Interfaz:** el acceso está aislado detrás de `IRenap` (`RenapHttpAdapter`).
- **Tiempos de espera:** 3 s de conexión y 8 s de lectura, configurables con `RENAP_READ_TIMEOUT`.

## Consecuencias

- Los tres servicios se pueden cambiar sin tocar casos de uso, porque cada uno está detrás de su
  interfaz.
- Las credenciales (SMTP, Silo, RENAP) solo existen en `.env` y en las variables del contenedor.
  `.env.example` documenta los nombres sin valores.
- La demostración requiere internet para RENAP y Gmail. Silo y PostgreSQL corren localmente.
- Respaldo: hay que respaldar los volúmenes `postgres-data` y `object-storage-data`, porque las
  referencias de la base de datos y los objetos deben mantenerse consistentes.
