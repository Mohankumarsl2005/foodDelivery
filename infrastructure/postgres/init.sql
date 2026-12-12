-- Executed on first container start (in addition to POSTGRES_DB creation).
-- Flyway (backend/src/main/resources/db/migration) owns the application schema;
-- this file only prepares extensions and an operator user for local tooling.
CREATE EXTENSION IF NOT EXISTS pgcrypto;
