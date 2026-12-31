CREATE SCHEMA stores;
GRANT USAGE ON SCHEMA stores TO menulabs_app;

CREATE TABLE stores.links (
    slug     text NOT NULL PRIMARY KEY,
    store_id uuid NOT NULL,
    CONSTRAINT links_store_key UNIQUE (store_id, slug)
);
GRANT SELECT, INSERT ON stores.links TO menulabs_app;

CREATE TABLE stores.profiles (
    store_id       uuid    NOT NULL PRIMARY KEY,
    version        integer NOT NULL,
    name           text    NOT NULL,
    slug           text    NOT NULL,
    currency       text    NOT NULL,
    time_zone      text    NOT NULL,
    brand_color    text,
    logo_id        uuid,
    cover_id       uuid,
    whatsapp_phone text,
    CONSTRAINT profiles_link_fkey FOREIGN KEY (store_id, slug) REFERENCES stores.links (store_id, slug)
);
ALTER TABLE stores.profiles ENABLE ROW LEVEL SECURITY, FORCE ROW LEVEL SECURITY;
CREATE POLICY store_isolation ON stores.profiles USING (store_id = current_setting('menulabs.store_id')::uuid);
GRANT SELECT, INSERT, UPDATE ON stores.profiles TO menulabs_app;
