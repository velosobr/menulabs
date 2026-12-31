CREATE TABLE admin.store_blocks (
    store_id   uuid        NOT NULL PRIMARY KEY,
    reason     text        NOT NULL,
    blocked_at timestamptz NOT NULL DEFAULT now()
);
ALTER TABLE admin.store_blocks ENABLE ROW LEVEL SECURITY, FORCE ROW LEVEL SECURITY;
CREATE POLICY store_isolation ON admin.store_blocks USING (store_id = current_setting('menulabs.store_id')::uuid);
GRANT SELECT, INSERT, DELETE ON admin.store_blocks TO menulabs_app;
