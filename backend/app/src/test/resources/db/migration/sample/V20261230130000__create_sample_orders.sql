CREATE TABLE sample.orders (
    store_id uuid NOT NULL,
    id       uuid NOT NULL,
    customer text NOT NULL,
    PRIMARY KEY (store_id, id),
    CONSTRAINT orders_customer_key UNIQUE (store_id, customer)
);
ALTER TABLE sample.orders ENABLE ROW LEVEL SECURITY, FORCE ROW LEVEL SECURITY;
CREATE POLICY store_isolation ON sample.orders USING (store_id = current_setting('menulabs.store_id')::uuid);
GRANT SELECT, INSERT, UPDATE, DELETE ON sample.orders TO menulabs_app;

CREATE TABLE sample.order_items (
    store_id uuid NOT NULL,
    id       uuid NOT NULL,
    order_id uuid NOT NULL,
    PRIMARY KEY (store_id, id),
    CONSTRAINT order_items_order_fkey FOREIGN KEY (store_id, order_id) REFERENCES sample.orders
);
CREATE INDEX order_items_order_idx ON sample.order_items (store_id, order_id);
ALTER TABLE sample.order_items ENABLE ROW LEVEL SECURITY, FORCE ROW LEVEL SECURITY;
CREATE POLICY store_isolation ON sample.order_items USING (store_id = current_setting('menulabs.store_id')::uuid);
GRANT SELECT, INSERT, UPDATE, DELETE ON sample.order_items TO menulabs_app;

CREATE VIEW sample.customers WITH (security_invoker) AS SELECT customer FROM sample.orders;
GRANT SELECT ON sample.customers TO menulabs_app;
