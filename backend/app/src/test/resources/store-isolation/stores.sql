WITH sample_link AS (
    INSERT INTO stores.links (slug, store_id) VALUES (gen_random_uuid()::text, current_setting('menulabs.store_id')::uuid) RETURNING slug, store_id
), sample_profile AS (
    INSERT INTO stores.profiles (store_id, version, name, slug, currency, time_zone)
    SELECT store_id, 1, 'Pastel da Feira', slug, 'BRL', 'America/Sao_Paulo' FROM sample_link RETURNING store_id
)
INSERT INTO stores.settings (store_id) SELECT store_id FROM sample_profile;
