-- =====================================================================
-- Typo-tolerant search on listings (pg_trgm, enabled in V1)
-- + accent-insensitive: "velo" finds "vélo", "demenagement" finds "déménagement".
-- =====================================================================

CREATE EXTENSION IF NOT EXISTS unaccent;

-- unaccent() cannot be used in an index as is (PostgreSQL does not consider it
-- "immutable"), so we wrap it in a function declared IMMUTABLE.
CREATE OR REPLACE FUNCTION immutable_unaccent(text)
    RETURNS text
    LANGUAGE sql IMMUTABLE PARALLEL SAFE STRICT
AS $$ SELECT public.unaccent('public.unaccent', $1) $$;

-- Replace the V1 title index by an accent-insensitive one, and index the description too
DROP INDEX IF EXISTS idx_listing_title_trgm;
CREATE INDEX idx_listing_title_trgm       ON listing USING gin (immutable_unaccent(title) gin_trgm_ops);
CREATE INDEX idx_listing_description_trgm ON listing USING gin (immutable_unaccent(description) gin_trgm_ops);
