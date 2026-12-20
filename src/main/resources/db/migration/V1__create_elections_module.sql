CREATE TABLE IF NOT EXISTS elections (
    id BIGSERIAL PRIMARY KEY,
    code VARCHAR(50) NOT NULL,
    name VARCHAR(150) NOT NULL,
    party_registration_deadline TIMESTAMPTZ NOT NULL,
    candidacy_registration_deadline TIMESTAMPTZ NOT NULL,
    voter_registration_deadline TIMESTAMPTZ NOT NULL,
    start_date TIMESTAMPTZ NOT NULL,
    end_date TIMESTAMPTZ NOT NULL,
    state VARCHAR(20) NOT NULL DEFAULT 'CONFIGURACION',
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ,
    version BIGINT NOT NULL DEFAULT 0,
    CONSTRAINT uq_elections_code UNIQUE (code),
    CONSTRAINT chk_election_state CHECK (state IN ('CONFIGURACION', 'PROGRAMADA', 'ABIERTA', 'CERRADA', 'PUBLICADA')),
    CONSTRAINT chk_election_calendar CHECK (
        party_registration_deadline < candidacy_registration_deadline
        AND candidacy_registration_deadline < voter_registration_deadline
        AND voter_registration_deadline <= start_date
        AND start_date < end_date
    )
);

CREATE UNIQUE INDEX IF NOT EXISTS uq_election_one_unpublished
    ON elections ((1)) WHERE state <> 'PUBLICADA';

CREATE TABLE IF NOT EXISTS election_change (
    id BIGSERIAL PRIMARY KEY,
    election_id BIGINT NOT NULL REFERENCES elections(id),
    previous_state VARCHAR(20) NOT NULL,
    new_state VARCHAR(20) NOT NULL,
    changed_at TIMESTAMPTZ NOT NULL,
    changed_by_user_id BIGINT NOT NULL,
    CONSTRAINT chk_election_change_state CHECK (
        previous_state IN ('CONFIGURACION', 'PROGRAMADA', 'ABIERTA', 'CERRADA', 'PUBLICADA')
        AND new_state IN ('CONFIGURACION', 'PROGRAMADA', 'ABIERTA', 'CERRADA', 'PUBLICADA')
    )
);

CREATE TABLE IF NOT EXISTS political_party (
    id BIGSERIAL PRIMARY KEY,
    code VARCHAR(50) NOT NULL UNIQUE,
    election_id BIGINT NOT NULL REFERENCES elections(id),
    created_by_user_id BIGINT NOT NULL,
    name VARCHAR(100) NOT NULL,
    acronym VARCHAR(10) NOT NULL,
    logo_file_id VARCHAR(255) NOT NULL,
    documentation_file_id VARCHAR(255) NOT NULL,
    phone VARCHAR(8) NOT NULL,
    state VARCHAR(20) NOT NULL DEFAULT 'PENDIENTE',
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ,
    version BIGINT NOT NULL DEFAULT 0,
    CONSTRAINT chk_party_state CHECK (state IN ('PENDIENTE', 'OBSERVADO', 'RECHAZADO', 'APROBADO')),
    CONSTRAINT chk_party_phone CHECK (phone ~ '^[0-9]{8}$')
);

CREATE UNIQUE INDEX IF NOT EXISTS uq_party_id_election ON political_party (id, election_id);

CREATE UNIQUE INDEX IF NOT EXISTS uq_party_name_active
    ON political_party (election_id, lower(btrim(name))) WHERE state <> 'RECHAZADO';
CREATE UNIQUE INDEX IF NOT EXISTS uq_party_acronym_active
    ON political_party (election_id, lower(btrim(acronym))) WHERE state <> 'RECHAZADO';
CREATE UNIQUE INDEX IF NOT EXISTS uq_party_representative_active
    ON political_party (election_id, created_by_user_id) WHERE state <> 'RECHAZADO';

CREATE TABLE IF NOT EXISTS candidacy (
    id BIGSERIAL PRIMARY KEY,
    election_id BIGINT NOT NULL REFERENCES elections(id),
    political_party_id BIGINT NOT NULL,
    created_by_user_id BIGINT NOT NULL,
    candidate_cui VARCHAR(20) NOT NULL,
    public_office VARCHAR(20) NOT NULL,
    municipality_code VARCHAR(10),
    photo_file_id VARCHAR(255) NOT NULL,
    legal_document_file_id VARCHAR(255) NOT NULL,
    state VARCHAR(20) NOT NULL DEFAULT 'PENDIENTE',
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ,
    version BIGINT NOT NULL DEFAULT 0,
    CONSTRAINT chk_candidacy_state CHECK (state IN ('PENDIENTE', 'OBSERVADO', 'RECHAZADO', 'APROBADO')),
    CONSTRAINT chk_candidacy_office CHECK (
        (public_office = 'PRESIDENCIA' AND municipality_code IS NULL)
        OR (public_office = 'ALCALDIA' AND municipality_code IS NOT NULL)
    ),
    CONSTRAINT chk_candidate_cui CHECK (candidate_cui ~ '^[0-9]{13}$'),
    CONSTRAINT fk_candidacy_party_election FOREIGN KEY (political_party_id, election_id)
        REFERENCES political_party(id, election_id)
);

CREATE UNIQUE INDEX IF NOT EXISTS uq_candidacy_candidate_active
    ON candidacy (election_id, candidate_cui) WHERE state <> 'RECHAZADO';
CREATE UNIQUE INDEX IF NOT EXISTS uq_candidacy_president_active
    ON candidacy (election_id, political_party_id)
    WHERE public_office = 'PRESIDENCIA' AND state <> 'RECHAZADO';
CREATE UNIQUE INDEX IF NOT EXISTS uq_candidacy_mayor_active
    ON candidacy (election_id, political_party_id, municipality_code)
    WHERE public_office = 'ALCALDIA' AND state <> 'RECHAZADO';

CREATE TABLE IF NOT EXISTS review_history (
    id BIGSERIAL PRIMARY KEY,
    political_party_id BIGINT REFERENCES political_party(id),
    candidacy_id BIGINT REFERENCES candidacy(id),
    previous_state VARCHAR(20) NOT NULL,
    new_state VARCHAR(20) NOT NULL,
    reason TEXT,
    reviewed_by_user_id BIGINT NOT NULL,
    reviewed_at TIMESTAMPTZ NOT NULL,
    CONSTRAINT chk_review_target_xor CHECK (
        (political_party_id IS NOT NULL AND candidacy_id IS NULL)
        OR (political_party_id IS NULL AND candidacy_id IS NOT NULL)
    ),
    CONSTRAINT chk_review_states CHECK (
        previous_state IN ('PENDIENTE', 'OBSERVADO', 'RECHAZADO', 'APROBADO')
        AND new_state IN ('PENDIENTE', 'OBSERVADO', 'RECHAZADO', 'APROBADO')
    ),
    CONSTRAINT chk_review_reason CHECK (
        new_state = 'APROBADO' OR (reason IS NOT NULL AND btrim(reason) <> '')
    )
);

CREATE TABLE IF NOT EXISTS polling_station (
    id BIGSERIAL PRIMARY KEY,
    election_id BIGINT NOT NULL REFERENCES elections(id),
    code VARCHAR(30) NOT NULL,
    name VARCHAR(150) NOT NULL,
    address VARCHAR(255) NOT NULL,
    department_code VARCHAR(10) NOT NULL,
    municipality_code VARCHAR(10) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ,
    CONSTRAINT uq_station_election_code UNIQUE (election_id, code)
);

CREATE INDEX IF NOT EXISTS ix_station_election_municipality
    ON polling_station (election_id, municipality_code);

CREATE TABLE IF NOT EXISTS electoral_table (
    id BIGSERIAL PRIMARY KEY,
    polling_station_id BIGINT NOT NULL REFERENCES polling_station(id),
    code VARCHAR(30) NOT NULL,
    capacity INTEGER NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ,
    CONSTRAINT uq_table_station_code UNIQUE (polling_station_id, code),
    CONSTRAINT chk_table_capacity CHECK (capacity > 0)
);
