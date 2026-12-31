INSERT INTO catalog.categories (store_id, id, position, name) VALUES (current_setting('menulabs.store_id')::uuid, 'lanches', 1, 'Lanches');
INSERT INTO catalog.products (store_id, id, category_id, position, version, name, featured, available, price, variants, groups)
VALUES (current_setting('menulabs.store_id')::uuid, 'x-salada', 'lanches', 1, 1, 'X-salada', true, true, 2200, '[]', '[]');
