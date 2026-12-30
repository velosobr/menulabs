-- Run once per database, by an administrator, with psql.
\getenv owner_password MENULABS_OWNER_PASSWORD
\getenv app_password MENULABS_APP_PASSWORD

CREATE ROLE menulabs_owner LOGIN PASSWORD :'owner_password';
CREATE ROLE menulabs_app LOGIN PASSWORD :'app_password';

ALTER DATABASE :"DBNAME" OWNER TO menulabs_owner;
REVOKE ALL ON DATABASE :"DBNAME" FROM PUBLIC;
GRANT CONNECT ON DATABASE :"DBNAME" TO menulabs_app;
