CREATE TABLE accounts.email_changes (
    user_id    uuid        NOT NULL PRIMARY KEY REFERENCES accounts.users ON DELETE CASCADE,
    new_email  text        NOT NULL,
    allowed_at timestamptz NOT NULL
);
GRANT SELECT, INSERT, DELETE ON accounts.email_changes TO menulabs_app;

GRANT UPDATE (email) ON accounts.users TO menulabs_app;
