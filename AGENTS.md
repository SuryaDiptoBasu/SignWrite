# AGENTS.md

This repository contains two distinct projects:

- `server code/` — Django backend
- `client code 3/` — Android app

## General rules

- Work in the smallest relevant scope. Avoid broad rewrites.
- Prefer targeted, well-tested changes over speculative cleanup.
- Do not edit generated build output, virtual environments, or downloaded dependency caches under build/, .venv/, .idea/, or similar folders.
- Preserve the existing project structure and naming conventions.
- If a fix touches both the Android client and the Django server, keep the change aligned with the API contract between them.

## Backend (Django)

Project root: `server code/`

Use the project venv when running Python commands:

- Python executable: `server code/.venv/bin/python`
- Django manage command: `server code/.venv/bin/python server code/manage.py ...`

Helpful commands:

- Check project status: `cd "server code" && .venv/bin/python manage.py check`
- Run the dev server: `cd "server code" && .venv/bin/python manage.py runserver 0.0.0.0:8000`
- Run tests: `cd "server code" && .venv/bin/python manage.py test`

Notes:

- The app uses SQLite at `server code/db.sqlite3`.
- Do not commit local database changes unless the task explicitly requires schema or seed data updates.
- Media uploads live under `server code/media/` and should be treated as runtime output, not source code.

## Android app

Project root: `client code 3/`

Use the Gradle wrapper from the Android project instead of a system Gradle install:

- `cd "client code 3" && ./gradlew assembleDebug`
- `cd "client code 3" && ./gradlew test`

Notes:

- The project is legacy Android with Gradle 4.2.2 and Kotlin 1.4.21.
- Keep compatibility with the existing dependency versions and compile SDK settings.
- If you need to update dependencies, do so intentionally and verify the build still runs.

## Safe workflow for agent tasks

1. Understand the exact bug or feature request before editing code.
2. Inspect the relevant backend or app files only.
3. Make the minimal fix.
4. Verify with the most focused command available:
   - Django: run `manage.py check` or the specific test file
   - Android: run the specific Gradle task needed for the changed module
5. Report the exact verification command and result in plain language.

## Files to avoid changing unless required

- `server code/.venv/`
- `server code/media/`
- `server code/db.sqlite3`
- `client code 3/app/build/`
- `client code 3/.idea/`
- Any generated source or binary output under build/ or generated/ directories

## Preferred implementation style

- Follow the codebase’s existing naming and structure.
- Keep imports, configuration, and view logic explicit and readable.
- Avoid adding unnecessary frameworks, packages, or migration churn.
- For Django APIs, prefer stable, explicit request handling and JSON responses when already used by the project.
