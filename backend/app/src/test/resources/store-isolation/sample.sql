WITH sample_order AS (
    INSERT INTO sample.orders (store_id, id, customer)
    VALUES (current_setting('menulabs.store_id')::uuid, gen_random_uuid(), 'Same customer in every store')
    RETURNING store_id, id
)
INSERT INTO sample.order_items (store_id, id, order_id)
SELECT store_id, gen_random_uuid(), id FROM sample_order;
