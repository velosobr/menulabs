CREATE SCHEMA sample;
GRANT USAGE ON SCHEMA sample TO menulabs_app;

CREATE TABLE sample.accounts (
    name text CONSTRAINT accounts_name_key UNIQUE
);
GRANT SELECT, INSERT ON sample.accounts TO menulabs_app;
