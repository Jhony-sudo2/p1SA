# Modelo de consistencia y privacidad del voto (sección 8)

## Requisitos

- Cada ciudadano emite **una sola papeleta por elección**. El registro de participación y la
  aceptación de la papeleta se confirman juntos, aun ante solicitudes simultáneas.
- Todo envío posterior, incluidos los reintentos, se rechaza con **409**.
- Una papeleta aceptada no se edita ni se elimina.
- La participación (**quién** votó) se registra por separado de la papeleta (**qué** votó). Ninguna
  tabla, evento, log, reporte ni correo puede relacionar a un ciudadano con sus selecciones.

## Registros

| Registro | Tabla | Contenido | Restricciones |
|---|---|---|---|
| Participación | `votaciones.voter_participation` | Elección, usuario, mesa y fecha y hora del voto | `UNIQUE (election_id, user_id)` |
| Papeleta emitida | `votaciones.ballot` | Id aleatorio, `ballot_token` (UUID aleatorio), elección, municipio y fecha truncada al día | Sin columna de usuario ni de mesa, sin FK hacia la participación |
| Selección | `votaciones.ballot_selection` | Cargo y candidatura, o voto en blanco | `UNIQUE (ballot_id, public_office)`, `CHECK` blanco XOR candidatura |

## Una sola papeleta por ciudadano

`CastVoteUseCase.execute` corre en **una transacción** de PostgreSQL:

1. **Bloqueo de la elección.** Se lee la elección con `SELECT … FOR UPDATE`
   (`findElectionByIdForUpdate`). El bloqueo:
   - serializa los votos de esa elección con el cierre (`ABIERTA → CERRADA`), que bloquea la misma
     fila, así que no se acepta ningún voto mientras se cierra ni después del cierre;
   - hace que dos solicitudes simultáneas del mismo ciudadano se atiendan una detrás de otra.
2. **Validaciones.**
   - La elección está `ABIERTA` y `startDate ≤ evaluationDate < endDate`.
   - El ciudadano está empadronado.
   - No tiene participación previa.
   - Hay exactamente una opción por cargo: una candidatura aprobada de su papeleta (la presidencia o
     la alcaldía de su municipio asignado) o el voto en blanco. No existe el voto nulo y se rechaza
     la papeleta que omita un cargo.
3. **Escritura conjunta.** Se inserta la participación (`saveAndFlush`) y después la papeleta con sus
   dos selecciones. El commit confirma las tres escrituras, o ninguna si algo falla.
4. **Garantía final.** Si dos transacciones llegaran a insertar la participación, la restricción
   `uq_participation_election_user` rechaza la segunda (`DataIntegrityViolationException` → 409) y su
   papeleta se revierte con ella. No puede existir una papeleta sin su participación ni dos
   participaciones del mismo ciudadano.
5. **Reintentos.** Un reintento después de una papeleta aceptada responde **409** "The voter has
   already voted in this election". No se exige idempotencia.
6. **Inmutabilidad.** No existe ningún endpoint ni caso de uso que edite o elimine papeletas o
   selecciones.

La prueba de integración `PostgreSqlRequirementsIT.concurrentVotesAcceptOneParticipationAndOneAnonymousBallot`
lanza votos simultáneos del mismo ciudadano contra PostgreSQL real (Testcontainers). Verifica que
queden exactamente una participación y una papeleta.

### Capacidad de mesa ante empadronamientos simultáneos

El empadronamiento inserta el registro y reserva un lugar en la misma transacción con un `UPDATE`
condicional atómico:

```sql
UPDATE elections.electoral_table SET capacity = capacity - 1
WHERE id = :tableId AND capacity > 0 ...
```

- Si la actualización afecta 0 filas, la mesa está llena: se lanza una excepción y se revierte la
  inserción.
- `CHECK (capacity >= 0)` impide valores negativos.
- `uq_registration_election_user` impide empadronar dos veces al mismo ciudadano.
- Lo verifica `PostgreSqlRequirementsIT.concurrentSeatReservationsCannotConsumeTheSameLastPlace`.

## Cómo se evita relacionar a un ciudadano con sus selecciones

| Vía de correlación | Medida |
|---|---|
| Claves o columnas compartidas | `ballot` y `ballot_selection` no guardan `user_id`, `electoral_table_id` ni ningún id de la participación. No hay FK entre ambas tablas |
| Orden de inserción (ids secuenciales) | Desde la migración V7, `ballot.id` y `ballot_selection.id` son enteros aleatorios de 63 bits (`votaciones.random_bigint_id()`). `ballot_token` es un UUID aleatorio. Ordenar papeletas por id no reproduce el orden de las participaciones (lo verifica `ballotOrderCannotBeMatchedWithParticipationOrder`) |
| Marca de tiempo | `voter_participation.voted_at` conserva la hora, necesaria para la auditoría de la jornada. `ballot.created_at` se trunca al día, así que no puede emparejarse por hora con la participación |
| Mesa | La papeleta guarda solo el municipio, que hace falta para contar la alcaldía y los resultados municipales, y no la mesa |
| Respuesta de la API | `POST /votes` responde únicamente `electionId`, `acceptedAt` y `accepted`, sin devolver las selecciones. No hay endpoint que consulte la papeleta emitida por un ciudadano |
| Eventos | El voto no publica eventos de aplicación |
| Logs | No se registran selecciones, papeletas ni el par ciudadano-voto |
| Correos | No se envía correo al votar. Las notificaciones solo cubren revisiones y empadronamientos |
| Reportes | El escrutinio agrega por cargo, candidatura y ámbito (`election_result`, `election_result_detail`). La participación pública solo expone totales y porcentajes |

**Limitación inherente:** en un ámbito con muy pocos votantes (por ejemplo, un municipio donde todos
votaron igual), el resultado agregado puede revelar el voto de cada uno. Este riesgo existe en
cualquier escrutinio con resultados por municipio, que el enunciado exige. El sistema no publica
resultados por mesa, lo que reduce ese riesgo.

## Escrutinio y publicación

- **Cierre.** Al pasar a `CERRADA`, en la misma transacción se consolidan los votos por cargo,
  candidatura y ámbito con estado `SIN_PUBLICAR`:
  - presidencia: nacional, departamental y municipal;
  - alcaldía: municipal.
- **Publicación.** Los resultados preliminares pasan a `PRELIMINAR`. La transición a `PUBLICADA` los
  pasa a `DEFINITIVO`. Las dos publicaciones usan el mismo conteo; solo cambia su estado.
- **Porcentajes.** Se calculan sobre el total de papeletas del ámbito, incluidos los votos en blanco,
  con dos decimales.
- **Antes de publicar.** Mientras la elección está abierta solo es pública la participación; no se
  exponen resultados por candidatura.
