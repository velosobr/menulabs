ALTER TABLE orders.orders
    ADD COLUMN tracking_code   text,
    ADD COLUMN idempotency_key uuid,
    ADD COLUMN request_hash    bytea;

-- Belongs to no store: it turns the link of a customer into a store. It never has the code.
CREATE TABLE orders.tracking_codes (
    code_hash bytea NOT NULL PRIMARY KEY,
    store_id  uuid  NOT NULL
);
GRANT SELECT, INSERT ON orders.tracking_codes TO menulabs_app;

ALTER TABLE orders.orders NO FORCE ROW LEVEL SECURITY;
UPDATE orders.orders SET tracking_code = translate(
    encode(substring(sha256(uuid_send(gen_random_uuid()) || uuid_send(gen_random_uuid())) FOR 16), 'base64'), '+/=', '-_'
);
INSERT INTO orders.tracking_codes (code_hash, store_id) SELECT sha256(convert_to(tracking_code, 'UTF8')), store_id FROM orders.orders;
ALTER TABLE orders.orders FORCE ROW LEVEL SECURITY;

ALTER TABLE orders.orders
    ALTER COLUMN tracking_code SET NOT NULL,
    ADD CONSTRAINT orders_tracking_code_key UNIQUE (store_id, tracking_code),
    ADD CONSTRAINT orders_idempotency_key UNIQUE (store_id, idempotency_key);
