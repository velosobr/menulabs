ALTER TABLE media.images
    ADD COLUMN unused_since timestamptz DEFAULT now(),
    ADD COLUMN removed_at timestamptz;

CREATE TABLE media.image_uses (
    store_id uuid NOT NULL,
    used_by  text NOT NULL,
    image_id uuid NOT NULL,
    PRIMARY KEY (store_id, used_by, image_id),
    CONSTRAINT image_uses_image_fkey FOREIGN KEY (store_id, image_id) REFERENCES media.images
);
ALTER TABLE media.image_uses ENABLE ROW LEVEL SECURITY, FORCE ROW LEVEL SECURITY;
CREATE POLICY store_isolation ON media.image_uses USING (store_id = current_setting('menulabs.store_id')::uuid);
GRANT SELECT, INSERT, UPDATE, DELETE ON media.image_uses TO menulabs_app;
