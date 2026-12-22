# Estrategia de integración con RENAP (sección 7)

## Servicio

El RENAP simulado expone:
- **Ciudadanos:** CUI, nombres, apellidos, fecha de nacimiento, departamento y municipio de
  residencia, indicador de habilitación y fecha de actualización.
- **Catálogos territoriales:** departamentos y municipios.

Requiere OAuth2 client credentials, reporta errores en Problem Details y puede presentar fallos y
demoras aleatorias, límite de frecuencia (429) y CUI reservados con fallos deterministas.

## Estrategia elegida: híbrida

| Datos | Estrategia | Motivo |
|---|---|---|
| **Ciudadanos** | **Consulta bajo demanda** por CUI en cada operación que decide elegibilidad | La habilitación, la edad y la residencia pueden cambiar. La decisión debe tomarse con el dato vigente de la fuente autorizada, y no se replican datos personales de toda la población |
| **Departamentos y municipios** | **Sincronización programada** hacia el esquema `territories` | Son pocos y casi estáticos, y se consultan en cada validación de centros y candidaturas. Una copia local evita una llamada a RENAP por operación y sigue funcionando si RENAP falla |

**Alternativas descartadas:**

| Alternativa | Por qué no |
|---|---|
| Migración o importación masiva de ciudadanos | Replica datos personales de personas que nunca usarán el sistema. Los datos envejecen y obliga a resolver la vigencia de todo el padrón. El enunciado no la exige |
| Sincronización periódica de ciudadanos | Mismo problema de privacidad. Además, entre dos sincronizaciones se tomarían decisiones con datos viejos (una inhabilitación reciente no se vería) |
| Consulta bajo demanda de los catálogos | Haría depender de RENAP cada alta de centro o candidatura y multiplicaría las llamadas sujetas al límite de frecuencia |

## Dónde se consulta a RENAP

| Operación | Módulo | Datos usados | Regla |
|---|---|---|---|
| Autorregistro (`POST /v1/users`) | users | Existencia, habilitación, nombres, fecha de nacimiento | El CUI debe existir y estar habilitado |
| Registro y corrección de candidatura | elections | Existencia, habilitación, fecha de nacimiento | Candidato habilitado y mayor de edad el día de la elección |
| Empadronamiento (`POST /v1/elections/{id}/register`) | votaciones | Habilitación, fecha de nacimiento, departamento y municipio | Habilitado, mayor de 18 años el día de la elección, y mesa asignada en su municipio de residencia |
| Sincronización de catálogos | territories | Departamentos y municipios | Se ejecuta al arrancar y cada 24 h (`territories.sync.initial-delay`, `territories.sync.delay`) |

Todas las llamadas pasan por la interfaz `IRenap` (módulo `integrations`). Su implementación,
`RenapHttpAdapter`, usa clientes HTTP declarativos con el token OAuth2 que administra Spring Security.

## Cómo se evitan duplicados

| Caso | Mecanismo |
|---|---|
| Dos cuentas con el mismo CUI | Se comprueba antes de consultar RENAP, y la restricción `users.uq_users_cui` actúa como garantía final ante carreras |
| Dos empadronamientos del mismo ciudadano | `votaciones.uq_registration_election_user (election_id, user_id)` |
| Dos candidaturas activas del mismo ciudadano | Índice único parcial `elections.uq_candidacy_candidate_active (election_id, candidate_cui)` |
| Departamentos y municipios repetidos al sincronizar | El código de RENAP es la clave primaria. La sincronización actualiza o inserta por código (*upsert*), así que repetirla no duplica filas |

## Cómo se verifica la vigencia

- **Sin caché de ciudadanos.** Cada decisión de elegibilidad (registro, candidatura, empadronamiento)
  consulta a RENAP en ese momento. Una inhabilitación o un cambio de residencia se aplica en la
  siguiente operación, sin depender de una sincronización. Por eso no hace falta comparar
  `updatedAt`.
- **Datos copiados y para qué.**
  - La cuenta guarda los nombres y la fecha de nacimiento del momento del registro, para el perfil.
  - El empadronamiento guarda el departamento, el municipio y la habilitación del momento de
    empadronarse (`enabled_at_registration`), para fijar la mesa asignada y auditar.
  - Ninguna de esas copias se usa para decidir elegibilidad: esas decisiones vuelven a consultar a
    RENAP.
- **Catálogos.** Se refrescan cada 24 h y en cada arranque. Si una sincronización falla, se conserva
  el último catálogo válido y se registra el error. Los códigos de departamento y municipio de centros
  y candidaturas se validan contra este catálogo local.

## Cómo se manejan los errores de conexión

- **Tiempos máximos:**
  - Conexión: 3 s.
  - Lectura: `RENAP_READ_TIMEOUT`, por defecto 8 s.
  - Superado el tiempo, la solicitud termina con 504 en vez de quedar bloqueada.
- **Traducción a Problem Details.** `IntegrationExceptionHandler` responde con
  `type: urn:problem:integration-failure`, `integration: RENAP` y `upstreamStatus` cuando existe:

| Condición en RENAP | Respuesta del sistema |
|---|---|
| Tiempo de espera agotado (conexión o lectura), 408 o 504 | **504** Gateway Timeout |
| No se puede conectar | **503** Service Unavailable |
| 503 o **429** (límite de frecuencia) | **503**, con `Retry-After` cuando RENAP lo envía |
| Otra respuesta de error (500, 400, etc.) | **502** Bad Gateway |
| 404 (CUI inexistente) | No es un fallo de integración: lo resuelve cada caso de uso (registro 400, candidatura 409, empadronamiento 422) |

- **Sin operaciones incompletas.** La consulta a RENAP ocurre **antes** de cualquier escritura del
  caso de uso. Si falla, se lanza la excepción y no se inserta la cuenta, la candidatura ni el
  empadronamiento. Si el error llega dentro de una transacción, esta se revierte.
- **Reintentos.** El backend no reintenta automáticamente, para no multiplicar las llamadas ante un
  límite de frecuencia ni superar el tiempo máximo. La respuesta 503 con `Retry-After` indica al
  cliente cuándo reintentar.
- **Fallo de los catálogos.** Si falla la sincronización programada, se registra el error y se
  conserva el catálogo local. La API sigue funcionando.
- **Demostración.** Los CUI reservados que entrega el curso producen el fallo o la demora
  deterministas. La colección los usa en `@renapFailureCui` y `@renapTimeoutCui`.

## Cómo se protege la información personal

- **Mínimo necesario.** No se importan ni se replican ciudadanos. Solo se guardan datos de quien crea
  una cuenta, se postula o se empadrona, y únicamente los campos que el caso de uso necesita.
- **Credenciales fuera de Git.** `RENAP_CLIENT_ID` y `RENAP_CLIENT_SECRET` llegan por variables de
  entorno. El token OAuth2 vive en memoria (Spring Security lo obtiene y renueva) y nunca se registra
  ni se devuelve.
- **Logs sin datos personales.** Los fallos de RENAP se registran con el tipo de fallo, el estado de
  RENAP y la clase de la causa, sin la traza: el mensaje de la causa contiene la URL
  `/citizens/{cui}`. No se registran CUI, nombres, fechas de nacimiento ni tokens.
- **Acceso restringido.** El perfil solo devuelve los datos de la propia cuenta. El padrón (que
  incluye el CUI) es exclusivo del administrador. La única respuesta pública con un dato de RENAP
  es el catálogo de candidaturas aprobadas, que identifica al candidato por su CUI
  (`candidateCui`), porque el sistema no guarda el nombre de los candidatos. Es una decisión a
  revisar: devolver el nombre consultado a RENAP en lugar del CUI reduciría la exposición.
- **Transporte cifrado.** La comunicación con RENAP es HTTPS.
- **Datos de prueba.** Los datos de demostración usan CUI del RENAP simulado del curso con nombres
  ficticios. Los listados exportados de RENAP (`citizens.txt`) están en `.gitignore`.
