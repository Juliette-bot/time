# Manage the database schema with Flyway

- Status: accepted
- Date: 2026-12

## Context and Problem Statement

The database schema changes as the project grows, and it must be identical in development, tests, preprod and prod. Demo data is useful in development but must never reach a platform with real users. How should the schema and the demo data be managed?

## Considered Options

- Let Hibernate generate the schema from the entities
- Flyway SQL migrations
- Liquibase

## Decision Outcome

Chosen option: "Flyway SQL migrations", because the schema is written in plain, reviewable SQL and versioned in Git, every environment applies the same migrations in the same order, and Flyway is a built-in Quarkus extension.

- Versioned migrations in `backend/src/main/resources/db/migration` (`V1__initial_schema.sql`, then `V2__...`). An applied migration is never edited: a new one is added.
- Demo data in a separate location, `db/demo-data`, as a repeatable migration (`R__demo_data.sql`). It skips itself if the data already exists.
- `quarkus.flyway.migrate-at-start=true`: migrations run when the backend starts.
- Hibernate never changes the schema (`schema-management.strategy=none`). In dev and tests it uses `validate`, so a mismatch between entities and tables fails at startup.
- Demo data is loaded in dev and tests only. In Docker it is included only if the image is built with `FLYWAY_LOCATIONS=db/migration,db/demo-data`.

### Consequences

- Good: the schema history is readable in Git and reviewed in pull requests.
- Good: database rules that Hibernate cannot generate (`CHECK` constraints, `pg_trgm`, GIN indexes) live in the migrations.
- Good: entity/table mismatches are caught at startup and in CI.
- Good: demo accounts (shared password) cannot reach prod by accident.
- Bad: each entity change needs a hand-written migration.
- Bad: a mistake in an applied migration cannot be fixed in place; it needs a new migration.
