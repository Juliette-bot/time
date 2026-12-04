# Use PostgreSQL with the pg_trgm extension

- Status: accepted
- Date: 2026-12

## Context and Problem Statement

The platform stores users, listings, discussions and time transactions, with strong relations between them, and needs a search on listing titles that tolerates typos. Which database should be used?

## Considered Options

- PostgreSQL
- MySQL / MariaDB
- A document database (MongoDB)
- A relational database plus a dedicated search engine (Elasticsearch, Meilisearch)

## Decision Outcome

Chosen option: "PostgreSQL", because the data is relational (time transactions link a creditor, a debtor and a proposal) and must stay consistent, PostgreSQL is open source and was already used in the Django version of the project, and its `pg_trgm` extension provides fuzzy search without running a separate search engine.

- PostgreSQL 16 (`postgres:16` image in `docker-compose.yml`).
- `pg_trgm` is enabled in the first Flyway migration (`CREATE EXTENSION IF NOT EXISTS pg_trgm`). It replaces Django's `TrigramSimilarity`.
- A GIN trigram index on `listing.title` (`idx_listing_title_trgm`) keeps fuzzy search fast.
- Business rules are also enforced in the database with `CHECK` constraints (allowed statuses, positive durations, creditor different from debtor).

### Consequences

- Good: integrity is guaranteed by the database itself (foreign keys, `CHECK` constraints, transactions).
- Good: typo-tolerant search with no extra service to install, secure and maintain.
- Good: same database engine in dev (Dev Services), tests, preprod and prod.
- Bad: trigram search is a PostgreSQL feature: changing database would mean rewriting the search.
- Bad: the search endpoint is not written yet; it will need native SQL to use `pg_trgm`.
