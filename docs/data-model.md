# Modelo físico de datos

Flyway crea el esquema (`src/main/resources/db/migration`, V1 a V7) y Hibernate lo valida al arrancar
(`ddl-auto: validate`). Este documento se obtuvo del esquema real que dejan las migraciones en una
base nueva (`pg_dump --schema-only`). Los diagramas en imagen están en `diagramas/db/`.

## Propiedad por módulo

Cada módulo es dueño de un esquema de PostgreSQL y solo él escribe en sus tablas. Las claves foráneas
existen únicamente dentro de un mismo esquema. Entre módulos se guardan identificadores lógicos
(`user_id`, `created_by_user_id`, `candidacy_id`, `electoral_table_id`, `municipality_code`), sin FK
cruzadas. La integridad entre módulos la valida la aplicación a través de la API pública del módulo
dueño (ver ADR-0001).

| Esquema | Módulo | Tablas |
|---|---|---|
| `users` | users | `users` |
| `elections` | elections | `elections`, `election_change`, `political_party`, `candidacy`, `review_history`, `polling_station`, `electoral_table` |
| `votaciones` | votaciones | `electoral_registration`, `voter_participation`, `ballot`, `ballot_selection`, `election_result`, `election_result_detail` |
| `territories` | territories | `department`, `municipality` |
| `notifications` | notifications | `notification` |
| `public` | Flyway | `flyway_schema_history` |

## Diagrama de tablas

```mermaid
erDiagram
  USERS_users {
    bigint id PK
    varchar_20 cui UK "NOT NULL"
    varchar_150 name "NOT NULL"
    varchar_150 last_name "NOT NULL"
    varchar_254 email UK "NOT NULL"
    varchar_255 password "BCrypt, NOT NULL"
    timestamp created_at "NOT NULL"
    boolean is_active "NOT NULL"
    date birth_date "NOT NULL"
    varchar_255 role "ADMIN | REVIEWER | USER"
  }

  ELECTIONS_elections {
    bigint id PK
    varchar_50 code UK
    varchar_150 name
    timestamptz party_registration_deadline
    timestamptz candidacy_registration_deadline
    timestamptz voter_registration_deadline
    timestamptz start_date
    timestamptz end_date
    varchar_20 state "CHECK estados"
    timestamptz created_at
    timestamptz updated_at
    bigint version "bloqueo optimista"
  }
  ELECTIONS_election_change {
    bigint id PK
    bigint election_id FK
    varchar_20 previous_state
    varchar_20 new_state
    timestamptz changed_at
    bigint changed_by_user_id "ref. lógica users"
  }
  ELECTIONS_political_party {
    bigint id PK
    varchar_50 code UK
    bigint election_id FK
    bigint created_by_user_id "representante, ref. lógica"
    varchar_100 name
    varchar_10 acronym
    varchar_255 logo_file_id
    varchar_255 documentation_file_id
    varchar_8 phone "CHECK 8 dígitos"
    varchar_20 state
    timestamptz created_at
    timestamptz updated_at
    bigint version
  }
  ELECTIONS_candidacy {
    bigint id PK
    bigint election_id FK
    bigint political_party_id FK "FK (party, election)"
    bigint created_by_user_id
    varchar_20 candidate_cui "CHECK 13 dígitos"
    varchar_20 public_office "PRESIDENCIA | ALCALDIA"
    varchar_10 municipality_code "solo ALCALDIA"
    varchar_255 photo_file_id
    varchar_255 legal_document_file_id
    varchar_20 state
    timestamptz created_at
    timestamptz updated_at
    bigint version
  }
  ELECTIONS_review_history {
    bigint id PK
    bigint political_party_id FK "XOR candidacy_id"
    bigint candidacy_id FK
    varchar_20 previous_state
    varchar_20 new_state
    text reason "obligatorio salvo APROBADO"
    bigint reviewed_by_user_id
    timestamptz reviewed_at
  }
  ELECTIONS_polling_station {
    bigint id PK
    bigint election_id FK
    varchar_30 code "UK (election_id, code)"
    varchar_150 name
    varchar_255 address
    varchar_10 department_code
    varchar_10 municipality_code
    timestamptz created_at
    timestamptz updated_at
  }
  ELECTIONS_electoral_table {
    bigint id PK
    bigint polling_station_id FK
    varchar_30 code "UK (station, code)"
    integer capacity "CHECK >= 0, capacidad disponible"
    timestamptz created_at
    timestamptz updated_at
  }

  VOTACIONES_electoral_registration {
    bigint id PK
    bigint election_id "UK (election_id, user_id)"
    bigint user_id
    bigint electoral_table_id
    varchar_10 department_code
    varchar_10 municipality_code
    boolean enabled_at_registration
    timestamptz registered_at
  }
  VOTACIONES_voter_participation {
    bigint id PK
    bigint election_id "UK (election_id, user_id)"
    bigint user_id
    bigint electoral_table_id
    timestamptz voted_at
  }
  VOTACIONES_ballot {
    bigint id PK "aleatorio (V7)"
    varchar_36 ballot_token UK "UUID aleatorio"
    bigint election_id
    varchar_10 municipality_code
    timestamptz created_at "truncado al día"
  }
  VOTACIONES_ballot_selection {
    bigint id PK "aleatorio (V7)"
    bigint ballot_id FK "UK (ballot_id, public_office)"
    varchar_20 public_office
    bigint candidacy_id "NULL si es blanco"
    boolean is_blank
  }
  VOTACIONES_election_result {
    bigint id PK
    bigint election_id "UK (election, office, scope, scope_code)"
    varchar_20 public_office
    varchar_20 scope "NACIONAL | DEPARTAMENTAL | MUNICIPAL"
    varchar_10 scope_code
    bigint blank_votes
    numeric_5_2 blank_percentage
    bigint total_votes
    varchar_20 publication_state "SIN_PUBLICAR | PRELIMINAR | DEFINITIVO"
    timestamptz calculated_at
    timestamptz published_at
  }
  VOTACIONES_election_result_detail {
    bigint id PK
    bigint election_result_id FK "UK (result, candidacy)"
    bigint candidacy_id
    bigint votes
    numeric_5_2 percentage
  }

  TERRITORIES_department {
    varchar_255 code PK
    varchar_255 name
  }
  TERRITORIES_municipality {
    varchar_255 code PK
    varchar_255 name
    varchar_255 department_id FK
  }

  NOTIFICATIONS_notification {
    bigint id PK
    bigint recipient_user_id
    varchar_254 recipient_email
    varchar_50 related_type "trámite"
    varchar_100 related_id
    varchar_100 template
    varchar_20 status "PENDIENTE | ENVIADA | FALLIDA"
    integer attempts "CHECK >= 0"
    timestamptz created_at
    timestamptz last_attempt_at
    varchar_200 failure_summary
  }

  ELECTIONS_elections ||--o{ ELECTIONS_election_change : "historial de estados"
  ELECTIONS_elections ||--o{ ELECTIONS_political_party : contiene
  ELECTIONS_elections ||--o{ ELECTIONS_candidacy : contiene
  ELECTIONS_elections ||--o{ ELECTIONS_polling_station : contiene
  ELECTIONS_political_party ||--o{ ELECTIONS_candidacy : postula
  ELECTIONS_political_party ||--o{ ELECTIONS_review_history : revisiones
  ELECTIONS_candidacy ||--o{ ELECTIONS_review_history : revisiones
  ELECTIONS_polling_station ||--|{ ELECTIONS_electoral_table : contiene
  VOTACIONES_ballot ||--|{ VOTACIONES_ballot_selection : "una por cargo"
  VOTACIONES_election_result ||--o{ VOTACIONES_election_result_detail : "votos por candidatura"
  TERRITORIES_department ||--o{ TERRITORIES_municipality : contiene
```

En el diagrama, `varchar_N` equivale a `character varying(N)` y `numeric_5_2` a `numeric(5,2)`.
Todas las columnas son `NOT NULL`, salvo las de auditoría (`updated_at`, `published_at`,
`last_attempt_at`, `failure_summary`), `candidacy.municipality_code`, `ballot_selection.candidacy_id`,
`review_history.reason` y las dos FK alternativas de `review_history`.

## Restricciones

### Claves primarias, únicas y foráneas

| Tabla | Restricción | Regla de negocio |
|---|---|---|
| `users.users` | `uq_users_cui`, `uq_users_email` | Una cuenta por CUI y por correo |
| `elections.elections` | `uq_elections_code` | Código de elección único |
| `elections.elections` | `uq_election_one_unpublished` (índice único parcial sobre `(1)` `WHERE state <> 'PUBLICADA'`) | Solo una elección sin publicar a la vez |
| `elections.political_party` | `uq_party_name_active`, `uq_party_acronym_active` (`lower(btrim(...))`, `WHERE state <> 'RECHAZADO'`) | Nombre y siglas únicos por elección entre solicitudes activas, sin distinguir mayúsculas ni espacios |
| `elections.political_party` | `uq_party_representative_active` | Un representante tiene como máximo un partido activo por elección |
| `elections.candidacy` | `uq_candidacy_president_active`, `uq_candidacy_mayor_active` | Una presidencia por partido y una alcaldía por partido y municipio entre solicitudes activas |
| `elections.candidacy` | `uq_candidacy_candidate_active` | Un ciudadano tiene como máximo una candidatura activa por elección |
| `elections.candidacy` | `fk_candidacy_party_election` → `political_party(id, election_id)` | La candidatura pertenece a un partido de la misma elección |
| `elections.polling_station` | `uq_station_election_code` | Código de centro único por elección |
| `elections.electoral_table` | `uq_table_station_code`; FK a `polling_station` | Código de mesa único por centro |
| `elections.review_history` | FK a `political_party` y a `candidacy` | Historial de revisión de cada solicitud |
| `votaciones.electoral_registration` | `uq_registration_election_user` | Un empadronamiento por ciudadano y elección |
| `votaciones.voter_participation` | `uq_participation_election_user` | Una participación (una papeleta) por ciudadano y elección |
| `votaciones.ballot` | `ballot_ballot_token_key` | Identificador aleatorio de la papeleta |
| `votaciones.ballot_selection` | `uq_ballot_selection_office`; FK a `ballot` | Exactamente una selección por cargo en cada papeleta |
| `votaciones.election_result` | `uq_result_election_office_scope` | Un conteo por elección, cargo y ámbito |
| `votaciones.election_result_detail` | `uq_result_detail_candidacy`; FK a `election_result` | Un total por candidatura dentro de un conteo |
| `territories.municipality` | `fk_municipality_department` | Cada municipio pertenece a un departamento |

### CHECK

| Tabla | Restricción | Condición |
|---|---|---|
| `elections` | `chk_election_calendar` | `party < candidacy < voter_registration ≤ start_date < end_date` |
| `elections` | `chk_election_state` | `CONFIGURACION, PROGRAMADA, ABIERTA, CERRADA, PUBLICADA` |
| `election_change` | `chk_election_change_state` | Estados anterior y nuevo válidos |
| `political_party` | `chk_party_state`, `chk_party_phone` | `PENDIENTE, OBSERVADO, RECHAZADO, APROBADO`; teléfono de 8 dígitos |
| `candidacy` | `chk_candidacy_state`, `chk_candidate_cui` | Estados válidos; CUI de 13 dígitos |
| `candidacy` | `chk_candidacy_office` | `PRESIDENCIA` sin municipio; `ALCALDIA` con municipio |
| `review_history` | `chk_review_target_xor` | Revisa un partido o una candidatura, nunca ambos |
| `review_history` | `chk_review_reason` | El motivo es obligatorio cuando el nuevo estado no es `APROBADO` |
| `electoral_table` | `chk_table_capacity` | `capacity >= 0`; la reserva atómica nunca la deja negativa |
| `ballot_selection` | `chk_ballot_selection_office` | `PRESIDENCIA, ALCALDIA` |
| `ballot_selection` | `chk_ballot_selection_blank_candidate` | Voto en blanco sin candidatura, o candidatura sin blanco |
| `election_result` | `chk_result_scope`, `chk_result_scope_code` | Ámbito válido; `scope_code = 'NACIONAL'` solo en el ámbito nacional |
| `election_result` | `chk_result_office_scope` | La alcaldía solo se cuenta en el ámbito municipal |
| `election_result` | `chk_result_publication_state` | `SIN_PUBLICAR, PRELIMINAR, DEFINITIVO` |
| `election_result` | `chk_result_nonnegative_counts`, `chk_result_percentages` | `total ≥ blancos ≥ 0`; porcentajes entre 0 y 100 |
| `election_result_detail` | `chk_result_detail_votes`, `chk_result_detail_percentage` | Votos ≥ 0; porcentaje entre 0 y 100 |
| `notification` | `chk_notification_status`, `chk_notification_attempts` | `PENDIENTE, ENVIADA, FALLIDA`; intentos ≥ 0 |
| `notification` | `chk_notification_attempt_state` | `PENDIENTE` sin intentos; `ENVIADA` o `FALLIDA` con al menos un intento y su fecha |

### Índices de consulta

`ix_station_election_municipality`, `ix_registration_election_municipality`,
`ix_registration_election_table`, `ix_participation_election_table`,
`ix_ballot_election_municipality`, `ix_ballot_selection_candidacy`,
`ix_election_result_publication`, `ix_election_result_detail_candidacy`,
`ix_notification_status_attempted` e `ix_notification_recipient_email`. Sirven al padrón, a la
participación, al escrutinio, a los resultados y a la bitácora.

## Decisiones del modelo relacionadas con la privacidad

- `voter_participation` registra **quién** votó (elección, usuario y mesa).
- `ballot` y `ballot_selection` registran **qué** se votó. No tienen columna de usuario ni de mesa,
  ni FK hacia `voter_participation`.
- Desde V7, `ballot.id` y `ballot_selection.id` son aleatorios (`votaciones.random_bigint_id()`), y
  `ballot.created_at` se trunca al día. Así ni el orden de inserción ni la hora permiten emparejar
  papeletas con participaciones. Ver [consistencia-privacidad-voto.md](consistencia-privacidad-voto.md).
