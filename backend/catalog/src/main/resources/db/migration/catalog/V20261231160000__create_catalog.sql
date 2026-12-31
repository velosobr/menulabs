CREATE SCHEMA catalog;
GRANT USAGE ON SCHEMA catalog TO menulabs_app;

CREATE TABLE catalog.categories (
    store_id uuid    NOT NULL,
    id       text    NOT NULL,
    position integer NOT NULL,
    name     text    NOT NULL,
    PRIMARY KEY (store_id, id)
);
ALTER TABLE catalog.categories ENABLE ROW LEVEL SECURITY, FORCE ROW LEVEL SECURITY;
CREATE POLICY store_isolation ON catalog.categories USING (store_id = current_setting('menulabs.store_id')::uuid);
GRANT SELECT, INSERT, UPDATE, DELETE ON catalog.categories TO menulabs_app;

CREATE TABLE catalog.products (
    store_id    uuid    NOT NULL,
    id          text    NOT NULL,
    category_id text    NOT NULL,
    position    integer NOT NULL,
    version     integer NOT NULL,
    name        text    NOT NULL,
    description text,
    allergens   text,
    image_id    uuid,
    featured    boolean NOT NULL,
    available   boolean NOT NULL,
    price       bigint,
    variants    jsonb   NOT NULL,
    groups      jsonb   NOT NULL,
    PRIMARY KEY (store_id, id),
    CONSTRAINT products_category_fkey FOREIGN KEY (store_id, category_id) REFERENCES catalog.categories,
    CONSTRAINT products_price_or_variants CHECK ((price IS NULL) = (jsonb_array_length(variants) > 0))
);
CREATE UNIQUE INDEX products_featured_key ON catalog.products (store_id, category_id) WHERE featured;
ALTER TABLE catalog.products ENABLE ROW LEVEL SECURITY, FORCE ROW LEVEL SECURITY;
CREATE POLICY store_isolation ON catalog.products USING (store_id = current_setting('menulabs.store_id')::uuid);
GRANT SELECT, INSERT, UPDATE, DELETE ON catalog.products TO menulabs_app;
