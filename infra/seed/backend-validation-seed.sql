INSERT INTO organizations (id, slug, legal_name)
VALUES ('11111111-1111-1111-1111-111111111111', 'fitlife', 'FitLife India Pvt Ltd')
ON CONFLICT (id) DO UPDATE
SET slug = EXCLUDED.slug,
    legal_name = EXCLUDED.legal_name;

INSERT INTO gyms (id, organization_id, slug, name, city, timezone)
VALUES
('22222222-2222-2222-2222-222222222221', '11111111-1111-1111-1111-111111111111', 'koramangala', 'FitLife Koramangala', 'Bengaluru', 'Asia/Kolkata'),
('22222222-2222-2222-2222-222222222222', '11111111-1111-1111-1111-111111111111', 'indiranagar', 'FitLife Indiranagar', 'Bengaluru', 'Asia/Kolkata')
ON CONFLICT (id) DO UPDATE
SET organization_id = EXCLUDED.organization_id,
    slug = EXCLUDED.slug,
    name = EXCLUDED.name,
    city = EXCLUDED.city,
    timezone = EXCLUDED.timezone;
