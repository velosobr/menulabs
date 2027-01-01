ALTER TABLE stores.settings
    ADD COLUMN fulfillment_version integer NOT NULL DEFAULT 1,
    ADD COLUMN fulfillment         jsonb   NOT NULL DEFAULT '{}';
