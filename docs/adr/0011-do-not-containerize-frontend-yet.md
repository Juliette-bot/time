# Do not containerize the frontend yet

- Status: accepted
- Date: 2026-12

## Context and Problem Statement

Docker Compose runs the database and the backend (see [ADR-0006](0006-dev-services-in-dev-and-compose-for-full-stack.md)). Should the Angular frontend also run in a container?

## Considered Options

- Add the frontend to Docker Compose now
- Run the frontend with the Angular CLI, outside Docker, for now

## Decision Outcome

Chosen option: "Run the frontend with the Angular CLI, outside Docker, for now", because `ng serve` gives instant hot reload, the frontend is still at its starting point, and where it will be hosted is not decided yet.

- Development: `ng serve` on `http://localhost:4200`, calling the backend on `http://localhost:8080`.
- The backend allows this origin through CORS (`quarkus.http.cors.origins=http://localhost:4200`).
- CI builds and tests the frontend separately (`frontend.yml`).
- This decision will be replaced by a new ADR when frontend deployment is decided.

### Consequences

- Good: fast feedback loop while building the interface.
- Good: no image or web server to maintain before it is needed.
- Bad: the full stack cannot be started with a single `docker compose up`.
- Bad: Node.js and npm must be installed locally to work on the frontend.
- Bad: the CORS origin is fixed to the local dev server and must change for preprod and prod.
