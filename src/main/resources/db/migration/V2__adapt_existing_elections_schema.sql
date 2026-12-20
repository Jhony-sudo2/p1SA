-- V1 initializes a new database. Existing installations are baselined at V1,
-- so this migration upgrades their Hibernate-created schema in place.

CREATE TABLE IF NOT EXISTS elections (
    id BIGSERIAL PRIMARY KEY,
    code VARCHAR(50) NOT NULL UNIQUE,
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
    CONSTRAINT chk_election_state CHECK (
        state IN ('CONFIGURACION', 'PROGRAMADA', 'ABIERTA', 'CERRADA', 'PUBLICADA')),
    CONSTRAINT chk_election_calendar CHECK (
        party_registration_deadline < candidacy_registration_deadline
        AND candidacy_registration_deadline < voter_registration_deadline
        AND voter_registration_deadline <= start_date
        AND start_date < end_date
    )
);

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
    CONSTRAINT uq_party_id_election UNIQUE (id, election_id),
    CONSTRAINT chk_party_state CHECK (state IN ('PENDIENTE', 'OBSERVADO', 'RECHAZADO', 'APROBADO')),
    CONSTRAINT chk_party_phone CHECK (phone ~ '^[0-9]{8}$')
);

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
        REFERENCES political_party (id, election_id)
);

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

ALTER TABLE elections ADD COLUMN IF NOT EXISTS updated_at TIMESTAMPTZ;
ALTER TABLE elections ADD COLUMN IF NOT EXISTS version BIGINT NOT NULL DEFAULT 0;
ALTER TABLE election_change ADD COLUMN IF NOT EXISTS previous_state VARCHAR(20);
ALTER TABLE election_change ADD COLUMN IF NOT EXISTS changed_at TIMESTAMPTZ;
ALTER TABLE election_change ADD COLUMN IF NOT EXISTS changed_by_user_id BIGINT;
ALTER TABLE political_party ADD COLUMN IF NOT EXISTS created_by_user_id BIGINT;
ALTER TABLE political_party ADD COLUMN IF NOT EXISTS logo_file_id VARCHAR(255);
ALTER TABLE political_party ADD COLUMN IF NOT EXISTS documentation_file_id VARCHAR(255);
ALTER TABLE political_party ADD COLUMN IF NOT EXISTS updated_at TIMESTAMPTZ;
ALTER TABLE political_party ADD COLUMN IF NOT EXISTS version BIGINT NOT NULL DEFAULT 0;
ALTER TABLE candidacy ADD COLUMN IF NOT EXISTS political_party_id BIGINT;
ALTER TABLE candidacy ADD COLUMN IF NOT EXISTS created_by_user_id BIGINT;
ALTER TABLE candidacy ADD COLUMN IF NOT EXISTS public_office VARCHAR(20);
ALTER TABLE candidacy ADD COLUMN IF NOT EXISTS photo_file_id VARCHAR(255);
ALTER TABLE candidacy ADD COLUMN IF NOT EXISTS legal_document_file_id VARCHAR(255);
ALTER TABLE candidacy ADD COLUMN IF NOT EXISTS updated_at TIMESTAMPTZ;
ALTER TABLE candidacy ADD COLUMN IF NOT EXISTS version BIGINT NOT NULL DEFAULT 0;
ALTER TABLE review_history ADD COLUMN IF NOT EXISTS reviewed_by_user_id BIGINT;

-- The previous entities used DATE and timestamp-without-time-zone values.
-- Interpret those values as UTC while converting them to OffsetDateTime columns.
DO $$
DECLARE
    item RECORD;
BEGIN
    FOR item IN
        SELECT table_name, column_name, data_type
        FROM information_schema.columns
        WHERE table_schema = current_schema()
          AND ((table_name = 'elections' AND column_name IN (
                    'party_registration_deadline', 'candidacy_registration_deadline',
                    'voter_registration_deadline', 'start_date', 'end_date', 'created_at', 'updated_at'))
            OR (table_name = 'election_change' AND column_name = 'changed_at')
            OR (table_name = 'political_party' AND column_name IN ('created_at', 'updated_at'))
            OR (table_name = 'candidacy' AND column_name IN ('created_at', 'updated_at'))
            OR (table_name = 'review_history' AND column_name = 'reviewed_at'))
    LOOP
        IF item.data_type = 'date' THEN
            EXECUTE format(
                'ALTER TABLE %I ALTER COLUMN %I TYPE TIMESTAMPTZ USING %I::timestamp AT TIME ZONE ''UTC''',
                item.table_name, item.column_name, item.column_name);
        ELSIF item.data_type = 'timestamp without time zone' THEN
            EXECUTE format(
                'ALTER TABLE %I ALTER COLUMN %I TYPE TIMESTAMPTZ USING %I AT TIME ZONE ''UTC''',
                item.table_name, item.column_name, item.column_name);
        END IF;
    END LOOP;
END $$;

ALTER TABLE elections ALTER COLUMN created_at SET DEFAULT CURRENT_TIMESTAMP;
UPDATE elections SET created_at = CURRENT_TIMESTAMP WHERE created_at IS NULL;
ALTER TABLE elections ALTER COLUMN created_at SET NOT NULL;
ALTER TABLE elections ALTER COLUMN state SET DEFAULT 'CONFIGURACION';

DO $$
BEGIN
    IF EXISTS (
        SELECT 1 FROM information_schema.columns
        WHERE table_schema = current_schema() AND table_name = 'election_change'
          AND column_name = 'previus_state'
    ) THEN
        EXECUTE 'UPDATE election_change SET previous_state = COALESCE(previous_state, previus_state::text)';
    END IF;
    IF EXISTS (
        SELECT 1 FROM information_schema.columns
        WHERE table_schema = current_schema() AND table_name = 'election_change'
          AND column_name = 'date'
    ) THEN
        EXECUTE 'UPDATE election_change SET changed_at = COALESCE(changed_at, "date"::timestamp AT TIME ZONE ''UTC'')';
    END IF;
    IF EXISTS (
        SELECT 1 FROM information_schema.columns
        WHERE table_schema = current_schema() AND table_name = 'election_change'
          AND column_name = 'change_by'
    ) THEN
        EXECUTE 'UPDATE election_change SET changed_by_user_id = COALESCE(changed_by_user_id, change_by)';
    END IF;
END $$;
UPDATE election_change
SET previous_state = COALESCE(previous_state, new_state, 'CONFIGURACION'),
    new_state = COALESCE(new_state, previous_state, 'CONFIGURACION'),
    changed_at = COALESCE(changed_at, CURRENT_TIMESTAMP),
    changed_by_user_id = COALESCE(changed_by_user_id, 0);
ALTER TABLE election_change ALTER COLUMN previous_state SET NOT NULL;
ALTER TABLE election_change ALTER COLUMN new_state SET NOT NULL;
ALTER TABLE election_change ALTER COLUMN changed_at SET NOT NULL;
ALTER TABLE election_change ALTER COLUMN changed_by_user_id SET NOT NULL;

DO $$
BEGIN
    IF EXISTS (
        SELECT 1 FROM information_schema.columns
        WHERE table_schema = current_schema() AND table_name = 'political_party'
          AND column_name = 'created_by'
    ) THEN
        EXECUTE 'UPDATE political_party SET created_by_user_id = COALESCE(created_by_user_id, created_by)';
    END IF;
    IF EXISTS (
        SELECT 1 FROM information_schema.columns
        WHERE table_schema = current_schema() AND table_name = 'political_party'
          AND column_name = 'logo'
    ) THEN
        EXECUTE 'UPDATE political_party SET logo_file_id = COALESCE(logo_file_id, logo::text)';
    END IF;
    IF EXISTS (
        SELECT 1 FROM information_schema.columns
        WHERE table_schema = current_schema() AND table_name = 'political_party'
          AND column_name = 'documentation'
    ) THEN
        EXECUTE 'UPDATE political_party SET documentation_file_id = COALESCE(documentation_file_id, documentation::text)';
    END IF;
END $$;
UPDATE political_party
SET created_by_user_id = COALESCE(created_by_user_id, 0),
    logo_file_id = COALESCE(logo_file_id, 'legacy:party:' || id || ':logo'),
    documentation_file_id = COALESCE(documentation_file_id, 'legacy:party:' || id || ':documentation'),
    created_at = COALESCE(created_at, CURRENT_TIMESTAMP);
ALTER TABLE political_party ALTER COLUMN election_id SET NOT NULL;
ALTER TABLE political_party ALTER COLUMN created_by_user_id SET NOT NULL;
ALTER TABLE political_party ALTER COLUMN logo_file_id SET NOT NULL;
ALTER TABLE political_party ALTER COLUMN documentation_file_id SET NOT NULL;
ALTER TABLE political_party ALTER COLUMN created_at SET DEFAULT CURRENT_TIMESTAMP;
ALTER TABLE political_party ALTER COLUMN created_at SET NOT NULL;
ALTER TABLE political_party ALTER COLUMN state SET DEFAULT 'PENDIENTE';

ALTER TABLE candidacy ALTER COLUMN municipality_code DROP NOT NULL;
DO $$
DECLARE
    legacy_column RECORD;
BEGIN
    FOR legacy_column IN
        SELECT column_name FROM information_schema.columns
        WHERE table_schema = current_schema() AND table_name = 'candidacy'
          AND lower(column_name) IN ('politicalparty_id', 'politicalpartyid')
    LOOP
        EXECUTE format(
            'UPDATE candidacy SET political_party_id = COALESCE(political_party_id, %I)',
            legacy_column.column_name);
    END LOOP;
    FOR legacy_column IN
        SELECT column_name FROM information_schema.columns
        WHERE table_schema = current_schema() AND table_name = 'candidacy'
          AND lower(column_name) IN ('photourl', 'photo_url')
    LOOP
        EXECUTE format(
            'UPDATE candidacy SET photo_file_id = COALESCE(photo_file_id, %I::text)',
            legacy_column.column_name);
    END LOOP;
    FOR legacy_column IN
        SELECT column_name FROM information_schema.columns
        WHERE table_schema = current_schema() AND table_name = 'candidacy'
          AND lower(column_name) IN ('legaldocument', 'legal_document')
    LOOP
        EXECUTE format(
            'UPDATE candidacy SET legal_document_file_id = COALESCE(legal_document_file_id, %I::text)',
            legacy_column.column_name);
    END LOOP;
END $$;
UPDATE candidacy AS candidate
SET created_by_user_id = COALESCE(candidate.created_by_user_id, party.created_by_user_id, 0),
    public_office = COALESCE(candidate.public_office,
        CASE WHEN NULLIF(BTRIM(candidate.municipality_code), '') IS NULL
             THEN 'PRESIDENCIA' ELSE 'ALCALDIA' END),
    municipality_code = NULLIF(BTRIM(candidate.municipality_code), ''),
    photo_file_id = COALESCE(candidate.photo_file_id, 'legacy:candidacy:' || candidate.id || ':photo'),
    legal_document_file_id = COALESCE(candidate.legal_document_file_id,
        'legacy:candidacy:' || candidate.id || ':legal-document'),
    created_at = COALESCE(candidate.created_at, CURRENT_TIMESTAMP)
FROM political_party AS party
WHERE party.id = candidate.political_party_id;
UPDATE candidacy
SET created_by_user_id = COALESCE(created_by_user_id, 0),
    public_office = COALESCE(public_office,
        CASE WHEN NULLIF(BTRIM(municipality_code), '') IS NULL
             THEN 'PRESIDENCIA' ELSE 'ALCALDIA' END),
    municipality_code = NULLIF(BTRIM(municipality_code), ''),
    photo_file_id = COALESCE(photo_file_id, 'legacy:candidacy:' || id || ':photo'),
    legal_document_file_id = COALESCE(legal_document_file_id,
        'legacy:candidacy:' || id || ':legal-document'),
    created_at = COALESCE(created_at, CURRENT_TIMESTAMP);
ALTER TABLE candidacy ALTER COLUMN election_id SET NOT NULL;
ALTER TABLE candidacy ALTER COLUMN political_party_id SET NOT NULL;
ALTER TABLE candidacy ALTER COLUMN created_by_user_id SET NOT NULL;
ALTER TABLE candidacy ALTER COLUMN candidate_cui SET NOT NULL;
ALTER TABLE candidacy ALTER COLUMN public_office SET NOT NULL;
ALTER TABLE candidacy ALTER COLUMN photo_file_id SET NOT NULL;
ALTER TABLE candidacy ALTER COLUMN legal_document_file_id SET NOT NULL;
ALTER TABLE candidacy ALTER COLUMN created_at SET DEFAULT CURRENT_TIMESTAMP;
ALTER TABLE candidacy ALTER COLUMN created_at SET NOT NULL;
ALTER TABLE candidacy ALTER COLUMN state SET DEFAULT 'PENDIENTE';

DO $$
BEGIN
    IF EXISTS (
        SELECT 1 FROM information_schema.columns
        WHERE table_schema = current_schema() AND table_name = 'review_history'
          AND column_name = 'reviewed_by'
    ) THEN
        EXECUTE 'UPDATE review_history SET reviewed_by_user_id = COALESCE(reviewed_by_user_id, reviewed_by)';
    END IF;
END $$;
ALTER TABLE review_history ALTER COLUMN political_party_id DROP NOT NULL;
ALTER TABLE review_history ALTER COLUMN candidacy_id DROP NOT NULL;
ALTER TABLE review_history ALTER COLUMN reason DROP NOT NULL;
UPDATE review_history
SET reviewed_by_user_id = COALESCE(reviewed_by_user_id, 0),
    reviewed_at = COALESCE(reviewed_at, CURRENT_TIMESTAMP);
ALTER TABLE review_history ALTER COLUMN previous_state SET NOT NULL;
ALTER TABLE review_history ALTER COLUMN new_state SET NOT NULL;
ALTER TABLE review_history ALTER COLUMN reviewed_by_user_id SET NOT NULL;
ALTER TABLE review_history ALTER COLUMN reviewed_at SET NOT NULL;

DO $$
BEGIN
    IF NOT EXISTS (SELECT 1 FROM pg_constraint WHERE conname = 'chk_election_state'
                   AND conrelid = 'elections'::regclass) THEN
        ALTER TABLE elections ADD CONSTRAINT chk_election_state
            CHECK (state IN ('CONFIGURACION', 'PROGRAMADA', 'ABIERTA', 'CERRADA', 'PUBLICADA')) NOT VALID;
    END IF;
    IF NOT EXISTS (SELECT 1 FROM pg_constraint WHERE conname = 'chk_election_calendar'
                   AND conrelid = 'elections'::regclass) THEN
        ALTER TABLE elections ADD CONSTRAINT chk_election_calendar CHECK (
            party_registration_deadline < candidacy_registration_deadline
            AND candidacy_registration_deadline < voter_registration_deadline
            AND voter_registration_deadline <= start_date
            AND start_date < end_date
        ) NOT VALID;
    END IF;
    IF NOT EXISTS (SELECT 1 FROM pg_constraint WHERE conname = 'chk_election_change_state'
                   AND conrelid = 'election_change'::regclass) THEN
        ALTER TABLE election_change ADD CONSTRAINT chk_election_change_state CHECK (
            previous_state IN ('CONFIGURACION', 'PROGRAMADA', 'ABIERTA', 'CERRADA', 'PUBLICADA')
            AND new_state IN ('CONFIGURACION', 'PROGRAMADA', 'ABIERTA', 'CERRADA', 'PUBLICADA')
        ) NOT VALID;
    END IF;
    IF NOT EXISTS (SELECT 1 FROM pg_constraint WHERE conname = 'chk_party_state'
                   AND conrelid = 'political_party'::regclass) THEN
        ALTER TABLE political_party ADD CONSTRAINT chk_party_state
            CHECK (state IN ('PENDIENTE', 'OBSERVADO', 'RECHAZADO', 'APROBADO')) NOT VALID;
    END IF;
    IF NOT EXISTS (SELECT 1 FROM pg_constraint WHERE conname = 'chk_party_phone'
                   AND conrelid = 'political_party'::regclass) THEN
        ALTER TABLE political_party ADD CONSTRAINT chk_party_phone
            CHECK (phone ~ '^[0-9]{8}$') NOT VALID;
    END IF;
    IF NOT EXISTS (SELECT 1 FROM pg_constraint WHERE conname = 'chk_candidacy_state'
                   AND conrelid = 'candidacy'::regclass) THEN
        ALTER TABLE candidacy ADD CONSTRAINT chk_candidacy_state
            CHECK (state IN ('PENDIENTE', 'OBSERVADO', 'RECHAZADO', 'APROBADO')) NOT VALID;
    END IF;
    IF NOT EXISTS (SELECT 1 FROM pg_constraint WHERE conname = 'chk_candidacy_office'
                   AND conrelid = 'candidacy'::regclass) THEN
        ALTER TABLE candidacy ADD CONSTRAINT chk_candidacy_office CHECK (
            (public_office = 'PRESIDENCIA' AND municipality_code IS NULL)
            OR (public_office = 'ALCALDIA' AND municipality_code IS NOT NULL)
        ) NOT VALID;
    END IF;
    IF NOT EXISTS (SELECT 1 FROM pg_constraint WHERE conname = 'chk_candidate_cui'
                   AND conrelid = 'candidacy'::regclass) THEN
        ALTER TABLE candidacy ADD CONSTRAINT chk_candidate_cui
            CHECK (candidate_cui ~ '^[0-9]{13}$') NOT VALID;
    END IF;
    IF NOT EXISTS (SELECT 1 FROM pg_constraint WHERE conname = 'chk_review_target_xor'
                   AND conrelid = 'review_history'::regclass) THEN
        ALTER TABLE review_history ADD CONSTRAINT chk_review_target_xor CHECK (
            (political_party_id IS NOT NULL AND candidacy_id IS NULL)
            OR (political_party_id IS NULL AND candidacy_id IS NOT NULL)
        ) NOT VALID;
    END IF;
    IF NOT EXISTS (SELECT 1 FROM pg_constraint WHERE conname = 'chk_review_states'
                   AND conrelid = 'review_history'::regclass) THEN
        ALTER TABLE review_history ADD CONSTRAINT chk_review_states CHECK (
            previous_state IN ('PENDIENTE', 'OBSERVADO', 'RECHAZADO', 'APROBADO')
            AND new_state IN ('PENDIENTE', 'OBSERVADO', 'RECHAZADO', 'APROBADO')
        ) NOT VALID;
    END IF;
    IF NOT EXISTS (SELECT 1 FROM pg_constraint WHERE conname = 'chk_review_reason'
                   AND conrelid = 'review_history'::regclass) THEN
        ALTER TABLE review_history ADD CONSTRAINT chk_review_reason CHECK (
            new_state = 'APROBADO' OR (reason IS NOT NULL AND btrim(reason) <> '')
        ) NOT VALID;
    END IF;
END $$;

CREATE UNIQUE INDEX IF NOT EXISTS uq_elections_code ON elections (code);
CREATE UNIQUE INDEX IF NOT EXISTS uq_election_one_unpublished
    ON elections ((1)) WHERE state <> 'PUBLICADA';
CREATE UNIQUE INDEX IF NOT EXISTS uq_party_id_election ON political_party (id, election_id);
CREATE UNIQUE INDEX IF NOT EXISTS uq_party_name_active
    ON political_party (election_id, lower(btrim(name))) WHERE state <> 'RECHAZADO';
CREATE UNIQUE INDEX IF NOT EXISTS uq_party_acronym_active
    ON political_party (election_id, lower(btrim(acronym))) WHERE state <> 'RECHAZADO';
CREATE UNIQUE INDEX IF NOT EXISTS uq_party_representative_active
    ON political_party (election_id, created_by_user_id) WHERE state <> 'RECHAZADO';
CREATE UNIQUE INDEX IF NOT EXISTS uq_candidacy_candidate_active
    ON candidacy (election_id, candidate_cui) WHERE state <> 'RECHAZADO';
CREATE UNIQUE INDEX IF NOT EXISTS uq_candidacy_president_active
    ON candidacy (election_id, political_party_id)
    WHERE public_office = 'PRESIDENCIA' AND state <> 'RECHAZADO';
CREATE UNIQUE INDEX IF NOT EXISTS uq_candidacy_mayor_active
    ON candidacy (election_id, political_party_id, municipality_code)
    WHERE public_office = 'ALCALDIA' AND state <> 'RECHAZADO';

DO $$
BEGIN
    IF NOT EXISTS (
        SELECT 1 FROM pg_constraint
        WHERE conname = 'fk_candidacy_party_election'
          AND conrelid = 'candidacy'::regclass
    ) THEN
        ALTER TABLE candidacy ADD CONSTRAINT fk_candidacy_party_election
            FOREIGN KEY (political_party_id, election_id)
            REFERENCES political_party (id, election_id);
    END IF;
END $$;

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
