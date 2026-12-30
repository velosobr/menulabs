CREATE SCHEMA orders;
GRANT USAGE ON SCHEMA orders TO menulabs_app;

CREATE TABLE orders.store_counters (
    store_id          uuid    NOT NULL PRIMARY KEY,
    last_order_number integer NOT NULL
);
ALTER TABLE orders.store_counters ENABLE ROW LEVEL SECURITY, FORCE ROW LEVEL SECURITY;
CREATE POLICY store_isolation ON orders.store_counters USING (store_id = current_setting('menulabs.store_id')::uuid);
GRANT SELECT, INSERT, UPDATE, DELETE ON orders.store_counters TO menulabs_app;

CREATE TABLE orders.orders (
    store_id       uuid        NOT NULL,
    id             uuid        NOT NULL,
    number         integer     NOT NULL,
    version        integer     NOT NULL,
    status         text        NOT NULL,
    fulfillment    text        NOT NULL,
    placed_at      timestamptz NOT NULL,
    customer_name  text        NOT NULL,
    customer_phone text        NOT NULL,
    currency       text        NOT NULL,
    subtotal       bigint      NOT NULL,
    delivery_fee   bigint      NOT NULL,
    total          bigint      NOT NULL,
    payment_method text        NOT NULL,
    payment_status text        NOT NULL,
    change_for     bigint,
    PRIMARY KEY (store_id, id),
    CONSTRAINT orders_number_key UNIQUE (store_id, number)
);
ALTER TABLE orders.orders ENABLE ROW LEVEL SECURITY, FORCE ROW LEVEL SECURITY;
CREATE POLICY store_isolation ON orders.orders USING (store_id = current_setting('menulabs.store_id')::uuid);
GRANT SELECT, INSERT, UPDATE, DELETE ON orders.orders TO menulabs_app;

CREATE TABLE orders.order_items (
    store_id     uuid    NOT NULL,
    order_id     uuid    NOT NULL,
    position     integer NOT NULL,
    product_id   text    NOT NULL,
    product_name text    NOT NULL,
    quantity     integer NOT NULL,
    unit_price   bigint  NOT NULL,
    total        bigint  NOT NULL,
    PRIMARY KEY (store_id, order_id, position),
    CONSTRAINT order_items_order_fkey FOREIGN KEY (store_id, order_id) REFERENCES orders.orders
);
ALTER TABLE orders.order_items ENABLE ROW LEVEL SECURITY, FORCE ROW LEVEL SECURITY;
CREATE POLICY store_isolation ON orders.order_items USING (store_id = current_setting('menulabs.store_id')::uuid);
GRANT SELECT, INSERT, UPDATE, DELETE ON orders.order_items TO menulabs_app;
