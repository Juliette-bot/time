# Use client-side rendering for the frontend

- Status: accepted
- Date: 2026-12

## Context and Problem Statement

The Angular CLI generated the frontend with server-side rendering (`@angular/ssr`, an Express server) and all routes prerendered at build time. Most of the platform is only useful once logged in (listings, discussions, time balance). Which rendering mode should the frontend use?

## Considered Options

- Keep server-side rendering and prerendering for all routes
- Client-side rendering only (single-page application)
- Hybrid: server-side rendering only for a few public pages

## Decision Outcome

Chosen option: "Client-side rendering only (single-page application)", because the content depends on the logged-in user, so search engine indexing brings little value, while server-side rendering adds a Node.js server to deploy and code that must also run outside the browser.

- The build produces static files only (HTML, JS, CSS), which any web server can host.
- Code can use browser APIs (`window`, `localStorage`) without guards.
- Not applied to the code yet. To do: remove `@angular/ssr`, `@angular/platform-server`, `express` and `@types/express`; delete `server.ts`, `main.server.ts`, `app.config.server.ts` and `app.routes.server.ts`; remove the `server`, `outputMode` and `ssr` options from `angular.json` and the `serve:ssr` script from `package.json`.

### Consequences

- Good: simpler build and deployment (static files, no Node.js server in production).
- Good: no server/browser differences to handle while learning Angular.
- Good: login tokens can be stored in the browser without extra work.
- Bad: public pages (e.g. a listing shared by link) are not pre-rendered for search engines and link previews.
- Bad: first display waits for the JavaScript to load.
- If public pages need indexing later, Angular can render chosen routes on the server again; that would be a new ADR.
