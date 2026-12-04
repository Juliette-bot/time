# Use Angular and Tailwind CSS for the frontend

- Status: accepted
- Date: 2026-12

## Context and Problem Statement

The platform needs a web frontend that consumes the Quarkus REST API. Which framework and which styling approach should be used?

## Considered Options

- Angular with Tailwind CSS
- React with a CSS library
- Vue.js
- Server-side templates rendered by Quarkus (Qute)

## Decision Outcome

Chosen option: "Angular with Tailwind CSS", because Angular is a complete, opinionated framework written in TypeScript (routing, forms, HTTP client and dependency injection built in), which matches the structured, typed approach of the Java backend and is widely used in companies. Tailwind CSS makes it possible to build and adjust the interface quickly without maintaining large custom stylesheets.

- Angular 21, project in `frontend/echange-temps`, generated with the Angular CLI.
- Tailwind CSS v4, loaded through PostCSS (`.postcssrc.json`) and `@import 'tailwindcss'` in `src/styles.css`. No `tailwind.config.js` is needed with v4: customizations go in a `@theme` block in the CSS.
- Unit tests with Vitest, formatting with Prettier, both checked in CI (`frontend.yml`).
- Rendering: client-side only (single-page application), see [ADR-0013](0013-use-client-side-rendering-for-frontend.md).

### Consequences

- Good: one framework covers routing, forms, HTTP calls and tests, with few extra libraries to choose.
- Good: TypeScript types can mirror the backend DTOs (and later be generated from OpenAPI).
- Good: utility classes keep styles next to the markup and the design consistent.
- Bad: Angular has a steep learning curve (RxJS, dependency injection, signals).
- Bad: long lists of Tailwind classes can make templates harder to read.
- Bad: Tailwind v4 targets modern browsers only (Safari 16.4 and later).
