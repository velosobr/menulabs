CREATE SCHEMA media;
GRANT USAGE ON SCHEMA media TO menulabs_app;

CREATE TABLE media.stores_with_images (
    store_id uuid NOT NULL PRIMARY KEY
);
GRANT SELECT, INSERT, UPDATE, DELETE ON media.stores_with_images TO menulabs_app;

CREATE TABLE media.images (
    store_id   uuid        NOT NULL,
    id         uuid        NOT NULL,
    created_at timestamptz NOT NULL DEFAULT now(),
    PRIMARY KEY (store_id, id)
);
ALTER TABLE media.images ENABLE ROW LEVEL SECURITY, FORCE ROW LEVEL SECURITY;
CREATE POLICY store_isolation ON media.images USING (store_id = current_setting('menulabs.store_id')::uuid);
GRANT SELECT, INSERT, UPDATE, DELETE ON media.images TO menulabs_app;

CREATE TABLE media.image_versions (
    store_id uuid    NOT NULL,
    image_id uuid    NOT NULL,
    width    integer NOT NULL,
    height   integer NOT NULL,
    PRIMARY KEY (store_id, image_id, width),
    CONSTRAINT image_versions_image_fkey FOREIGN KEY (store_id, image_id) REFERENCES media.images ON DELETE CASCADE
);
ALTER TABLE media.image_versions ENABLE ROW LEVEL SECURITY, FORCE ROW LEVEL SECURITY;
CREATE POLICY store_isolation ON media.image_versions USING (store_id = current_setting('menulabs.store_id')::uuid);
GRANT SELECT, INSERT, UPDATE, DELETE ON media.image_versions TO menulabs_app;
