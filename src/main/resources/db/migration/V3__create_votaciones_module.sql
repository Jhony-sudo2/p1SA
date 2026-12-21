CREATE TABLE IF NOT EXISTS electoral_registration (
    id BIGSERIAL PRIMARY KEY,
    election_id BIGINT NOT NULL,
    user_id BIGINT NOT NULL,
    electoral_table_id BIGINT NOT NULL,
    department_code VARCHAR(10) NOT NULL,
    municipality_code VARCHAR(10) NOT NULL,
    enabled_at_registration BOOLEAN NOT NULL,
    registered_at TIMESTAMPTZ NOT NULL,
    CONSTRAINT uq_registration_election_user UNIQUE (election_id, user_id)
);

CREATE INDEX IF NOT EXISTS ix_registration_election_table
    ON electoral_registration (election_id, electoral_table_id);
CREATE INDEX IF NOT EXISTS ix_registration_election_municipality
    ON electoral_registration (election_id, municipality_code);

CREATE TABLE IF NOT EXISTS voter_participation (
    id BIGSERIAL PRIMARY KEY,
    election_id BIGINT NOT NULL,
    user_id BIGINT NOT NULL,
    electoral_table_id BIGINT NOT NULL,
    voted_at TIMESTAMPTZ NOT NULL,
    CONSTRAINT uq_participation_election_user UNIQUE (election_id, user_id)
);

CREATE INDEX IF NOT EXISTS ix_participation_election_table
    ON voter_participation (election_id, electoral_table_id);

CREATE TABLE IF NOT EXISTS ballot (
    id BIGSERIAL PRIMARY KEY,
    ballot_token VARCHAR(36) NOT NULL UNIQUE,
    election_id BIGINT NOT NULL,
    municipality_code VARCHAR(10) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX IF NOT EXISTS ix_ballot_election_municipality
    ON ballot (election_id, municipality_code);

CREATE TABLE IF NOT EXISTS ballot_selection (
    id BIGSERIAL PRIMARY KEY,
    ballot_id BIGINT NOT NULL REFERENCES ballot(id),
    public_office VARCHAR(20) NOT NULL,
    candidacy_id BIGINT,
    is_blank BOOLEAN NOT NULL,
    CONSTRAINT uq_ballot_selection_office UNIQUE (ballot_id, public_office),
    CONSTRAINT chk_ballot_selection_office
        CHECK (public_office IN ('PRESIDENCIA', 'ALCALDIA')),
    CONSTRAINT chk_ballot_selection_blank_candidate
        CHECK ((is_blank AND candidacy_id IS NULL) OR (NOT is_blank AND candidacy_id IS NOT NULL))
);

CREATE INDEX IF NOT EXISTS ix_ballot_selection_candidacy
    ON ballot_selection (candidacy_id) WHERE candidacy_id IS NOT NULL;

CREATE TABLE IF NOT EXISTS election_result (
    id BIGSERIAL PRIMARY KEY,
    election_id BIGINT NOT NULL,
    public_office VARCHAR(20) NOT NULL,
    scope VARCHAR(20) NOT NULL,
    scope_code VARCHAR(10) NOT NULL,
    blank_votes BIGINT NOT NULL DEFAULT 0,
    blank_percentage NUMERIC(5, 2) NOT NULL DEFAULT 0,
    total_votes BIGINT NOT NULL DEFAULT 0,
    publication_state VARCHAR(20) NOT NULL DEFAULT 'SIN_PUBLICAR',
    calculated_at TIMESTAMPTZ NOT NULL,
    published_at TIMESTAMPTZ,
    CONSTRAINT uq_result_election_office_scope
        UNIQUE (election_id, public_office, scope, scope_code),
    CONSTRAINT chk_result_public_office CHECK (public_office IN ('PRESIDENCIA', 'ALCALDIA')),
    CONSTRAINT chk_result_scope CHECK (scope IN ('NACIONAL', 'DEPARTAMENTAL', 'MUNICIPAL')),
    CONSTRAINT chk_result_scope_code CHECK (
        (scope = 'NACIONAL' AND scope_code = 'NACIONAL')
        OR (scope <> 'NACIONAL' AND scope_code <> 'NACIONAL')
    ),
    CONSTRAINT chk_result_office_scope CHECK (
        public_office = 'PRESIDENCIA' OR scope = 'MUNICIPAL'
    ),
    CONSTRAINT chk_result_publication_state
        CHECK (publication_state IN ('SIN_PUBLICAR', 'PRELIMINAR', 'DEFINITIVO')),
    CONSTRAINT chk_result_nonnegative_counts
        CHECK (blank_votes >= 0 AND total_votes >= blank_votes),
    CONSTRAINT chk_result_percentages
        CHECK (blank_percentage >= 0 AND blank_percentage <= 100)
);

CREATE INDEX IF NOT EXISTS ix_election_result_publication
    ON election_result (election_id, publication_state);

CREATE TABLE IF NOT EXISTS election_result_detail (
    id BIGSERIAL PRIMARY KEY,
    election_result_id BIGINT NOT NULL REFERENCES election_result(id),
    candidacy_id BIGINT NOT NULL,
    votes BIGINT NOT NULL DEFAULT 0,
    percentage NUMERIC(5, 2) NOT NULL DEFAULT 0,
    CONSTRAINT uq_result_detail_candidacy UNIQUE (election_result_id, candidacy_id),
    CONSTRAINT chk_result_detail_votes CHECK (votes >= 0),
    CONSTRAINT chk_result_detail_percentage CHECK (percentage >= 0 AND percentage <= 100)
);

CREATE INDEX IF NOT EXISTS ix_election_result_detail_candidacy
    ON election_result_detail (candidacy_id);
