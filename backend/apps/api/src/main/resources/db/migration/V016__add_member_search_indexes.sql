CREATE EXTENSION IF NOT EXISTS pg_trgm;

CREATE INDEX CONCURRENTLY idx_members_org_created_id
    ON members (organization_id, created_at DESC, id DESC);

CREATE INDEX CONCURRENTLY idx_members_full_name_trgm
    ON members USING gin (lower(full_name) gin_trgm_ops);

CREATE INDEX CONCURRENTLY idx_members_email_trgm
    ON members USING gin (lower(email) gin_trgm_ops)
    WHERE email IS NOT NULL;

CREATE INDEX CONCURRENTLY idx_members_member_code_trgm
    ON members USING gin (lower(member_code) gin_trgm_ops);

CREATE INDEX CONCURRENTLY idx_members_phone_number_trgm
    ON members USING gin (phone_number gin_trgm_ops);

CREATE INDEX CONCURRENTLY idx_member_tag_assignments_org_tag_member
    ON member_tag_assignments (organization_id, tag_id, member_id);
