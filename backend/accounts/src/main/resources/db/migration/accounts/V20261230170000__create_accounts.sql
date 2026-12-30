CREATE SCHEMA accounts;
GRANT USAGE ON SCHEMA accounts TO menulabs_app;

CREATE TABLE accounts.users (
    id            uuid        NOT NULL PRIMARY KEY,
    name          text        NOT NULL,
    email         text        NOT NULL CONSTRAINT users_email_key UNIQUE,
    password_hash text        NOT NULL,
    created_at    timestamptz NOT NULL
);
GRANT SELECT, INSERT ON accounts.users TO menulabs_app;

CREATE TABLE accounts.sessions (
    id                   uuid        NOT NULL PRIMARY KEY,
    user_id              uuid        NOT NULL REFERENCES accounts.users ON DELETE CASCADE,
    authenticated_at     timestamptz NOT NULL,
    expires_at           timestamptz NOT NULL,
    last_used_token_hash bytea
);
CREATE INDEX sessions_user_idx ON accounts.sessions (user_id);
GRANT SELECT, INSERT, UPDATE, DELETE ON accounts.sessions TO menulabs_app;

CREATE TABLE accounts.refresh_tokens (
    token_hash    bytea       NOT NULL PRIMARY KEY,
    session_id    uuid        NOT NULL REFERENCES accounts.sessions ON DELETE CASCADE,
    previous_hash bytea,
    created_at    timestamptz NOT NULL
);
CREATE INDEX refresh_tokens_session_idx ON accounts.refresh_tokens (session_id);
GRANT SELECT, INSERT, DELETE ON accounts.refresh_tokens TO menulabs_app;

CREATE TABLE accounts.store_members (
    user_id  uuid NOT NULL REFERENCES accounts.users ON DELETE CASCADE,
    store_id uuid NOT NULL,
    role     text NOT NULL,
    PRIMARY KEY (user_id, store_id)
);
GRANT SELECT, INSERT ON accounts.store_members TO menulabs_app;
