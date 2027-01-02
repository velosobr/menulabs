WITH sample_link AS (
    INSERT INTO stores.links (slug, store_id) VALUES (gen_random_uuid()::text, current_setting('menulabs.store_id')::uuid) RETURNING slug, store_id
), sample_profile AS (
    INSERT INTO stores.profiles (store_id, version, name, slug, currency, time_zone)
    SELECT store_id, 1, 'Pastel da Feira', slug, 'BRL', 'America/Sao_Paulo' FROM sample_link RETURNING store_id
), sample_settings AS (
    INSERT INTO stores.settings (store_id, payment)
    SELECT store_id,
        '{"methods":["PIX"],"pix":{"keyType":"CPF","key":"12345678909","receiverName":"Pastel da Feira","receiverCity":"Cidade Exemplo"}}'
    FROM sample_profile RETURNING store_id
)
INSERT INTO stores.pix_changes (store_id, payment_version, account_id, to_type, to_hint, key_changed)
SELECT store_id, 1, '0b9f6f0e-6d0c-4a53-9a55-3f1f1f0c7a12', 'CPF', '***.456.789-**', true FROM sample_settings;
