CREATE TABLE gyms (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id UUID NOT NULL REFERENCES organizations(id),
    slug VARCHAR(100) NOT NULL,
    name VARCHAR(255) NOT NULL,
    city VARCHAR(120) NOT NULL,
    timezone VARCHAR(60) NOT NULL DEFAULT 'Asia/Kolkata',
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    CONSTRAINT uk_gyms_org_slug UNIQUE (organization_id, slug)
);

CREATE INDEX idx_gyms_organization_id ON gyms (organization_id);
