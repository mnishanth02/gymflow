CREATE TABLE member_tags (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id UUID NOT NULL REFERENCES organizations(id),
    name VARCHAR(80) NOT NULL,
    archived_at TIMESTAMPTZ,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE UNIQUE INDEX uk_member_tags_org_name_normalized
    ON member_tags (organization_id, lower(name));

CREATE UNIQUE INDEX uk_member_tags_org_id
    ON member_tags (organization_id, id);

CREATE UNIQUE INDEX CONCURRENTLY uk_members_org_id_idx
    ON members (organization_id, id);

ALTER TABLE members
    ADD CONSTRAINT uk_members_org_id UNIQUE USING INDEX uk_members_org_id_idx;

CREATE TABLE member_tag_assignments (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id UUID NOT NULL REFERENCES organizations(id),
    member_id UUID NOT NULL,
    tag_id UUID NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    CONSTRAINT uk_member_tag_assignments_member_tag UNIQUE (member_id, tag_id),
    CONSTRAINT fk_member_tag_assignments_member
        FOREIGN KEY (organization_id, member_id)
        REFERENCES members (organization_id, id)
        ON DELETE CASCADE,
    CONSTRAINT fk_member_tag_assignments_tag
        FOREIGN KEY (organization_id, tag_id)
        REFERENCES member_tags (organization_id, id)
        ON DELETE CASCADE
);

CREATE INDEX idx_member_tags_org_active
    ON member_tags (organization_id, name)
    WHERE archived_at IS NULL;

CREATE INDEX idx_member_tag_assignments_org_member
    ON member_tag_assignments (organization_id, member_id);

CREATE INDEX idx_member_tag_assignments_org_tag
    ON member_tag_assignments (organization_id, tag_id);
