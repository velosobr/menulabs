ALTER TABLE stores.settings
    ADD COLUMN payment_version integer NOT NULL DEFAULT 1,
    ADD COLUMN payment         jsonb   NOT NULL DEFAULT '{}';

CREATE TABLE stores.pix_changes (
    store_id        uuid        NOT NULL REFERENCES stores.settings,
    payment_version integer     NOT NULL,
    changed_at      timestamptz NOT NULL DEFAULT now(),
    account_id      uuid        NOT NULL,
    from_type       text,
    from_hint       text,
    to_type         text,
    to_hint         text,
    key_changed     boolean     NOT NULL,
    PRIMARY KEY (store_id, payment_version),
    CONSTRAINT pix_changes_from_check CHECK ((from_type IS NULL) = (from_hint IS NULL)),
    CONSTRAINT pix_changes_to_check CHECK ((to_type IS NULL) = (to_hint IS NULL)),
    CONSTRAINT pix_changes_side_check CHECK (num_nonnulls(from_type, to_type) > 0)
);
ALTER TABLE stores.pix_changes ENABLE ROW LEVEL SECURITY, FORCE ROW LEVEL SECURITY;
CREATE POLICY store_isolation ON stores.pix_changes USING (store_id = current_setting('menulabs.store_id')::uuid);
GRANT SELECT, INSERT ON stores.pix_changes TO menulabs_app;
