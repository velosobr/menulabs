INSERT INTO orders.store_counters (store_id, last_order_number, last_change)
VALUES (current_setting('menulabs.store_id')::uuid, 1, 1);

WITH sample_order AS (
    INSERT INTO orders.orders (
        store_id, id, number, version, status, fulfillment, placed_at, customer_name, customer_phone,
        currency, subtotal, delivery_fee, total, payment_method, payment_status, source, address
    )
    VALUES (
        current_setting('menulabs.store_id')::uuid, gen_random_uuid(), 1, 1, 'RECEIVED', 'PICKUP', now(), 'Same customer in every store',
        '+5511900000000', 'BRL', 2200, 0, 2200, 'CARD', 'PENDING', 'STOREFRONT',
        '{"street": "Same address in every store", "number": "1"}'
    )
    RETURNING store_id, id
), sample_change AS (
    INSERT INTO orders.order_changes (store_id, sequence, order_id) SELECT store_id, 1, id FROM sample_order
)
INSERT INTO orders.order_items (store_id, order_id, position, product_id, product_name, quantity, unit_price, total, note, groups)
SELECT store_id, id, 0, 'x-salada', 'X-salada', 1, 2200, 2200, 'Same note in every store', '[]' FROM sample_order;
