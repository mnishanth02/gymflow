CREATE TABLE role_assignments (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_account_id UUID NOT NULL REFERENCES user_accounts(id),
    organization_id UUID REFERENCES organizations(id),
    gym_id UUID REFERENCES gyms(id),
    role_code VARCHAR(60) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    CONSTRAINT chk_role_scope_present CHECK (
        organization_id IS NOT NULL OR gym_id IS NOT NULL
    )
);

CREATE INDEX idx_role_assignments_user_account_id ON role_assignments (user_account_id);
CREATE INDEX idx_role_assignments_organization_id ON role_assignments (organization_id);
CREATE INDEX idx_role_assignments_gym_id ON role_assignments (gym_id);
