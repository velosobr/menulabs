ALTER TABLE orders.store_counters ADD COLUMN last_change bigint NOT NULL DEFAULT 0;

CREATE TABLE orders.order_changes (
    store_id uuid   NOT NULL,
    sequence bigint NOT NULL,
    order_id uuid   NOT NULL,
    PRIMARY KEY (store_id, sequence),
    CONSTRAINT order_changes_order_fkey FOREIGN KEY (store_id, order_id) REFERENCES orders.orders
);
ALTER TABLE orders.order_changes ENABLE ROW LEVEL SECURITY, FORCE ROW LEVEL SECURITY;
CREATE POLICY store_isolation ON orders.order_changes USING (store_id = current_setting('menulabs.store_id')::uuid);
GRANT SELECT, INSERT, UPDATE, DELETE ON orders.order_changes TO menulabs_app;
