CREATE TABLE orders.order_events (
    store_id     uuid        NOT NULL,
    order_id     uuid        NOT NULL,
    position     integer     NOT NULL,
    occurred_at  timestamptz NOT NULL,
    actor        text        NOT NULL,
    account_id   uuid,
    from_status  text,
    to_status    text,
    from_payment text,
    to_payment   text,
    reason       text,
    reason_text  text,
    PRIMARY KEY (store_id, order_id, position),
    CONSTRAINT order_events_order_fkey FOREIGN KEY (store_id, order_id) REFERENCES orders.orders,
    CONSTRAINT order_events_actor_check CHECK (actor IN ('CUSTOMER', 'MEMBER', 'UNKNOWN') AND (actor = 'MEMBER') = (account_id IS NOT NULL)),
    CONSTRAINT order_events_change_check CHECK (num_nonnulls(to_status, to_payment) = 1),
    CONSTRAINT order_events_reason_check CHECK (coalesce(to_status IN ('REJECTED', 'CANCELLED'), false) = (reason IS NOT NULL)),
    CONSTRAINT order_events_reason_text_check CHECK (reason_text IS NULL OR reason IS NOT NULL)
);
ALTER TABLE orders.order_events ENABLE ROW LEVEL SECURITY;
CREATE POLICY store_isolation ON orders.order_events USING (store_id = current_setting('menulabs.store_id')::uuid);
GRANT SELECT, INSERT ON orders.order_events TO menulabs_app;

-- Nobody recorded who registered the orders of the store before this table.
ALTER TABLE orders.orders NO FORCE ROW LEVEL SECURITY;
INSERT INTO orders.order_events (store_id, order_id, position, occurred_at, actor, to_status)
SELECT store_id, id, 1, placed_at, CASE source WHEN 'MANUAL' THEN 'UNKNOWN' ELSE 'CUSTOMER' END, 'RECEIVED' FROM orders.orders;
INSERT INTO orders.order_events (store_id, order_id, position, occurred_at, actor, from_status, to_status)
SELECT store_id, id, 2, placed_at, 'UNKNOWN', 'RECEIVED', 'ACCEPTED' FROM orders.orders WHERE source = 'MANUAL';
ALTER TABLE orders.orders FORCE ROW LEVEL SECURITY;
ALTER TABLE orders.order_events FORCE ROW LEVEL SECURITY;

CREATE INDEX orders_open_idx ON orders.orders (store_id, number) WHERE status NOT IN ('COMPLETED', 'REJECTED', 'CANCELLED');
