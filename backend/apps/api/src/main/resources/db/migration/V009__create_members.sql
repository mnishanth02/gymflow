CREATE TABLE members (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id UUID NOT NULL REFERENCES organizations(id),
    member_code VARCHAR(20) NOT NULL,
    check_in_identity VARCHAR(64) NOT NULL,
    full_name VARCHAR(255) NOT NULL,
    email VARCHAR(320),
    phone_number VARCHAR(30) NOT NULL,
    status VARCHAR(40) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    CONSTRAINT uk_members_org_member_code UNIQUE (organization_id, member_code),
    CONSTRAINT uk_members_org_check_in_identity UNIQUE (organization_id, check_in_identity),
    CONSTRAINT uk_members_org_email UNIQUE (organization_id, email),
    CONSTRAINT uk_members_org_phone_number UNIQUE (organization_id, phone_number)
);

CREATE INDEX idx_members_organization_id ON members (organization_id);
CREATE INDEX idx_members_created_at ON members (created_at DESC);
