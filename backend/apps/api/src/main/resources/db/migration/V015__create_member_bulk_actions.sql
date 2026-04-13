CREATE TABLE member_bulk_actions (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id UUID NOT NULL REFERENCES organizations(id),
    idempotency_key UUID NOT NULL,
    request_hash VARCHAR(128) NOT NULL,
    action_type VARCHAR(40) NOT NULL,
    tag_id UUID,
    requested_count INTEGER NOT NULL,
    affected_count INTEGER NOT NULL,
    executed_by UUID NOT NULL REFERENCES user_accounts(id),
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    CONSTRAINT ck_member_bulk_actions_type CHECK (action_type IN ('ASSIGN_TAG', 'REMOVE_TAG')),
    CONSTRAINT uk_member_bulk_actions_org_idempotency UNIQUE (organization_id, idempotency_key),
    CONSTRAINT fk_member_bulk_actions_tag
        FOREIGN KEY (organization_id, tag_id)
        REFERENCES member_tags (organization_id, id)
);

CREATE INDEX idx_member_bulk_actions_scope_created
    ON member_bulk_actions (organization_id, created_at DESC);
