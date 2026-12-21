CREATE TABLE IF NOT EXISTS users (
    id BIGSERIAL PRIMARY KEY,
    cui VARCHAR(20) NOT NULL,
    name VARCHAR(150) NOT NULL,
    last_name VARCHAR(150) NOT NULL,
    email VARCHAR(254) NOT NULL,
    password VARCHAR(255) NOT NULL,
    created_at TIMESTAMP NOT NULL,
    is_active BOOLEAN NOT NULL,
    birth_date DATE NOT NULL,
    role VARCHAR(255) NOT NULL,
    CONSTRAINT uq_users_cui UNIQUE (cui),
    CONSTRAINT uq_users_email UNIQUE (email)
);

CREATE TABLE IF NOT EXISTS department (
    code VARCHAR(255) PRIMARY KEY,
    name VARCHAR(255) NOT NULL
);

CREATE TABLE IF NOT EXISTS municipality (
    code VARCHAR(255) PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    department_id VARCHAR(255) NOT NULL,
    CONSTRAINT fk_municipality_department
        FOREIGN KEY (department_id) REFERENCES department (code)
);

CREATE TABLE IF NOT EXISTS notification (
    id BIGSERIAL PRIMARY KEY,
    recipient_user_id BIGINT NOT NULL,
    recipient_email VARCHAR(254) NOT NULL,
    related_type VARCHAR(50) NOT NULL,
    related_id VARCHAR(100) NOT NULL,
    template VARCHAR(100) NOT NULL,
    status VARCHAR(20) NOT NULL,
    attempts INTEGER NOT NULL DEFAULT 0,
    created_at TIMESTAMPTZ NOT NULL,
    last_attempt_at TIMESTAMPTZ,
    failure_summary VARCHAR(200),
    CONSTRAINT chk_notification_status CHECK (status IN ('PENDIENTE', 'ENVIADA', 'FALLIDA')),
    CONSTRAINT chk_notification_attempts CHECK (attempts >= 0),
    CONSTRAINT chk_notification_attempt_state CHECK (
        (status = 'PENDIENTE' AND attempts = 0 AND last_attempt_at IS NULL)
        OR (status IN ('ENVIADA', 'FALLIDA') AND attempts > 0 AND last_attempt_at IS NOT NULL)
    )
);

CREATE INDEX IF NOT EXISTS ix_notification_status_attempted
    ON notification (status, last_attempt_at DESC);
CREATE INDEX IF NOT EXISTS ix_notification_recipient_email
    ON notification (LOWER(recipient_email));
