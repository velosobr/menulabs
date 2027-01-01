CREATE TABLE stores.settings (
    store_id      uuid    NOT NULL PRIMARY KEY REFERENCES stores.profiles,
    paused        boolean NOT NULL DEFAULT false,
    hours_version integer NOT NULL DEFAULT 1,
    hours         jsonb   NOT NULL DEFAULT '[]'
);

ALTER TABLE stores.profiles NO FORCE ROW LEVEL SECURITY;
INSERT INTO stores.settings (store_id) SELECT store_id FROM stores.profiles;
ALTER TABLE stores.profiles FORCE ROW LEVEL SECURITY;

ALTER TABLE stores.settings ENABLE ROW LEVEL SECURITY, FORCE ROW LEVEL SECURITY;
CREATE POLICY store_isolation ON stores.settings USING (store_id = current_setting('menulabs.store_id')::uuid);
GRANT SELECT, INSERT, UPDATE ON stores.settings TO menulabs_app;
