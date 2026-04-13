CREATE TABLE member_search_presets (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id UUID NOT NULL REFERENCES organizations(id),
    user_account_id UUID NOT NULL REFERENCES user_accounts(id),
    name VARCHAR(120) NOT NULL,
    filters JSONB NOT NULL,
    schema_version INTEGER NOT NULL DEFAULT 1,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    CONSTRAINT ck_member_search_presets_schema_version CHECK (schema_version = 1),
    CONSTRAINT ck_member_search_presets_filters_object CHECK (jsonb_typeof(filters) = 'object')
);

CREATE UNIQUE INDEX uk_member_search_presets_scope_name_normalized
    ON member_search_presets (organization_id, user_account_id, lower(name));

CREATE INDEX idx_member_search_presets_scope
    ON member_search_presets (organization_id, user_account_id, created_at DESC);
