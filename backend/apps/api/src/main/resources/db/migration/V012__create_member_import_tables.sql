-- Import session tracking
CREATE TABLE member_import_sessions (
    id                  UUID PRIMARY KEY,
    organization_id     UUID NOT NULL REFERENCES organizations(id),
    idempotency_key     UUID NOT NULL,
    file_name           VARCHAR(255) NOT NULL,
    file_size_bytes     BIGINT NOT NULL,
    file_hash           VARCHAR(128) NOT NULL,
    total_rows          INTEGER NOT NULL DEFAULT 0,
    processed_rows      INTEGER NOT NULL DEFAULT 0,
    succeeded_rows      INTEGER NOT NULL DEFAULT 0,
    failed_rows         INTEGER NOT NULL DEFAULT 0,
    skipped_rows        INTEGER NOT NULL DEFAULT 0,
    status              VARCHAR(40) NOT NULL DEFAULT 'VALIDATING',
    duplicate_handling  VARCHAR(20) NOT NULL DEFAULT 'REJECT',
    validate_only       BOOLEAN NOT NULL DEFAULT FALSE,
    initiated_by        UUID NOT NULL REFERENCES user_accounts(id),
    error_message       TEXT,
    created_at          TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at          TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    completed_at        TIMESTAMPTZ,
    
    CONSTRAINT ck_import_status CHECK (status IN (
        'VALIDATING', 'PROCESSING', 'COMPLETED', 'COMPLETED_WITH_FAILURES', 'VALIDATED', 'FAILED'
    )),
    CONSTRAINT ck_duplicate_handling CHECK (duplicate_handling IN (
        'REJECT', 'SKIP'
    ))
);

CREATE UNIQUE INDEX uk_import_sessions_org_idempotency
    ON member_import_sessions (organization_id, idempotency_key);

CREATE INDEX idx_import_sessions_org_status_created
    ON member_import_sessions (organization_id, status, created_at DESC);

CREATE INDEX idx_import_sessions_org_cursor
    ON member_import_sessions (organization_id, created_at DESC, id DESC);

-- Per-row failure tracking
CREATE TABLE member_import_failures (
    id                  UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    import_session_id   UUID NOT NULL REFERENCES member_import_sessions(id) ON DELETE CASCADE,
    row_number          INTEGER NOT NULL,
    raw_data            JSONB NOT NULL,
    field_name          VARCHAR(100),
    error_code          VARCHAR(100) NOT NULL,
    error_detail        TEXT NOT NULL,
    created_at          TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    
    CONSTRAINT ck_error_code_not_blank CHECK (error_code <> '')
);

CREATE UNIQUE INDEX uk_import_failure_row_field_error
    ON member_import_failures (import_session_id, row_number, error_code, COALESCE(field_name, ''));

CREATE INDEX idx_import_failures_session_row
    ON member_import_failures (import_session_id, row_number, id);

-- Track which members were created by which import
ALTER TABLE members
    ADD COLUMN import_session_id UUID REFERENCES member_import_sessions(id);

CREATE INDEX idx_members_import_session
    ON members (import_session_id)
    WHERE import_session_id IS NOT NULL;
