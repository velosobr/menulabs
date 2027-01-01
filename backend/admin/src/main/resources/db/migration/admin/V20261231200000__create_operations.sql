CREATE SCHEMA admin;
GRANT USAGE ON SCHEMA admin TO menulabs_app;

CREATE TABLE admin.operations (
    id               uuid        NOT NULL PRIMARY KEY,
    performed_at     timestamptz NOT NULL DEFAULT now(),
    administrator_id uuid        NOT NULL,
    type             text        NOT NULL,
    store_id         uuid,
    account_id       uuid,
    reason           text,
    CONSTRAINT operations_target_check CHECK (num_nonnulls(store_id, account_id) = 1)
);
CREATE INDEX operations_performed_at_idx ON admin.operations (performed_at);
GRANT SELECT, INSERT ON admin.operations TO menulabs_app;

CREATE FUNCTION admin.refuse_change() RETURNS trigger LANGUAGE plpgsql AS $$
BEGIN
    RAISE EXCEPTION 'The record of the operations never changes';
END
$$;
CREATE TRIGGER operations_never_change BEFORE UPDATE OR DELETE OR TRUNCATE ON admin.operations
    FOR EACH STATEMENT EXECUTE FUNCTION admin.refuse_change();
