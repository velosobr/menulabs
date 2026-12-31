CREATE TABLE accounts.password_reset_tokens (
    token_hash bytea       NOT NULL PRIMARY KEY,
    user_id    uuid        NOT NULL REFERENCES accounts.users ON DELETE CASCADE,
    expires_at timestamptz NOT NULL
);
CREATE INDEX password_reset_tokens_user_idx ON accounts.password_reset_tokens (user_id);
GRANT SELECT, INSERT, DELETE ON accounts.password_reset_tokens TO menulabs_app;

-- PostgreSQL also asks for it to lock the row of the account.
GRANT UPDATE (password_hash) ON accounts.users TO menulabs_app;
