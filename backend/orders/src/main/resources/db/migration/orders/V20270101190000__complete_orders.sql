ALTER TABLE orders.orders
    ADD COLUMN source  text NOT NULL DEFAULT 'STOREFRONT',
    ADD COLUMN address jsonb;
ALTER TABLE orders.orders ALTER COLUMN source DROP DEFAULT;

ALTER TABLE orders.order_items
    ADD COLUMN variant_name text,
    ADD COLUMN note         text,
    ADD COLUMN groups       jsonb NOT NULL DEFAULT '[]';
ALTER TABLE orders.order_items ALTER COLUMN groups DROP DEFAULT;
