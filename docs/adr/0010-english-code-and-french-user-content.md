# English for code and docs, French for user-facing content

- Status: accepted
- Date: 2026-12

## Context and Problem Statement

The project was started with French names (Django models `annonces`, `UserDiscussion`), while its users are French speakers. Which language should be used for the code, the database, the documentation and the content shown to users?

## Considered Options

- Everything in French
- Everything in English
- English for code and docs, French for user-facing content

## Decision Outcome

Chosen option: "English for code and docs, French for user-facing content", because English is the standard for code and open-source projects, which makes the project readable by any contributor and consistent with Java and Angular naming, while the platform's users are French speakers.

In English:

- Code: classes, methods, variables, packages (`listing`, `discussion`, `transaction`).
- Database: tables, columns and stored enum values (`offer`, `request`, `pending`), mapped by `LowercaseEnumConverter`.
- Documentation, ADRs, code comments, commit messages and CI step names.

In French:

- Validation and error messages returned by the API (e.g. "Le titre est obligatoire", "Annonce introuvable").
- The Angular interface.
- Demo data (`R__demo_data.sql`).

### Consequences

- Good: names follow the conventions of the languages and frameworks used.
- Good: the project is open to non-French-speaking contributors.
- Good: users only see French.
- Bad: two languages side by side in the code (English names, French messages).
- Bad: the French tables from the Django version had to be renamed when porting the schema.
