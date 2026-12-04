# Use the French government address API

- Status: accepted
- Date: 2026-12

## Context and Problem Statement

Exchanges happen between neighbours, so users and listings need a reliable location (today a postal code on the user). Typing addresses or postal codes by hand leads to mistakes. Which source should be used to look up and validate French addresses?

## Considered Options

- Free text, validated only by format (5-digit postal code)
- The French government address API (API Adresse, based on the Base Adresse Nationale)
- A commercial geocoding API (Google Maps, Mapbox)

## Decision Outcome

Chosen option: "The French government address API", because it is free, requires no API key or account, relies on official open data (Base Adresse Nationale), and covers exactly the platform's area (France).

- First use: make sure users enter real, existing addresses (suggestions from the official database instead of free text).
- Later use: the coordinates returned by the API can place listings on a map (feature not planned yet).
- The database already enforces the postal code format (`CHECK (postal_code ~ '^[0-9]{5}$')`).
- Not implemented yet. Whether the API is called from the browser or through the backend is decided when the feature is built.

### Consequences

- Good: no cost, no key to protect, no user tracking by a commercial provider.
- Good: official, regularly updated data, with coordinates ready for a future map.
- Bad: dependency on an external service: the form must still work if the API is unavailable.
- Bad: France only, which matches the current scope of the platform.
