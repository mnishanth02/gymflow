CREATE UNIQUE INDEX uk_members_org_phone_number_comparable
    ON members (
        organization_id,
        (
            CASE
                WHEN regexp_replace(coalesce(phone_number, ''), '\D', '', 'g') ~ '^091\d{10}$'
                    THEN substring(regexp_replace(coalesce(phone_number, ''), '\D', '', 'g') FROM 4)
                WHEN regexp_replace(coalesce(phone_number, ''), '\D', '', 'g') ~ '^0\d{10}$'
                    THEN substring(regexp_replace(coalesce(phone_number, ''), '\D', '', 'g') FROM 2)
                WHEN regexp_replace(coalesce(phone_number, ''), '\D', '', 'g') ~ '^91\d{10}$'
                    THEN substring(regexp_replace(coalesce(phone_number, ''), '\D', '', 'g') FROM 3)
                ELSE CASE
                    WHEN left(coalesce(phone_number, ''), 1) = '+'
                        THEN '+' || regexp_replace(coalesce(phone_number, ''), '\D', '', 'g')
                    ELSE regexp_replace(coalesce(phone_number, ''), '\D', '', 'g')
                END
            END
        )
    );
