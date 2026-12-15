# AGENTS.md: Group 4 Restaurant Ordering System

Working rules for everyone on the team, and for any AI coding assistant helping us. Read this before writing code.

## Project

CSYE 6300 (Software Design Patterns) final project. A restaurant ordering system whose main purpose is to show GoF design patterns implemented by hand and working together. Grading cares about the patterns being visible and correctly applied, so clarity beats cleverness.

- Repo root is the `Final Project` folder. Code lives in `code/` (backend in `code/backend`, frontend in `code/frontend`).
- `internal/` holds planning docs and contracts: `internal/implementation-plan.md`, `internal/contracts/`.
- `milestones/` holds what we submit; `internal/m1-doc/` rebuilds the Milestone 1 PDF and `internal/m2-doc/` the Milestone 2 PDF.

## Pattern ownership (three patterns each: two in Milestone 1, one in Milestone 2)

| Member | Milestone 1 | Milestone 2 | Packages |
|---|---|---|---|
| Sujay | Composite, Factory Method | Facade | `domain/menu`, `facade`, `api/Menu*`, `persistence`, `demo` framework, README |
| Sakshi | Builder, Decorator | State (order lifecycle) | `domain/order`, order endpoints |
| Ganesh | Command, Observer | Singleton (`Kitchen`) | `domain/kitchen`, kitchen endpoints |
| Thejashvi | Strategy, Adapter | Template Method (checkout flow) | `domain/pricing`, `domain/payment`, `domain/checkout`, checkout endpoints |

Milestone 2 patterns can be started early, but they are presented as Milestone 2 work.

Don't implement a pattern in someone else's area without telling them, so every pattern has one clear owner for grading.

## Code conventions

- Base package is `com.group4bistro`. Sub-packages go under it.
- Only `BistroApplication.java` has a `main` method.
- Access modifiers are `public` or `private` only. No `protected`, and no package-private (always write a modifier). Enum constructors are written as `private`. Abstract classes use `public` constructors and `public abstract` methods.
- Demo console output and code comments must not use numbered step labels like "1." or "Step 2" (the professor's preference).

## Architecture rules

- `domain/` is plain Java. **No Spring imports** in `domain/`, ever. This is where every design pattern lives, so the grader can read each pattern without framework noise.
- Spring annotations belong in `api/`, `facade/`, `persistence/`, `demo/`, and `config/` only.
- Controllers stay thin and call `RestaurantFacade`. They never reach into domain packages to do work.
- Storage always sits behind an interface in `persistence/` (for example `MenuRepository`). The app uses the database versions in `persistence/jpa`: H2 in memory under the default `dev` profile, or Postgres under the `postgres` profile (`DB_PROFILE=postgres` in `code/backend/.env`). The in-memory versions remain for plain unit tests. Tables come from Flyway migrations in `src/main/resources/db/migration`, and Hibernate only validates against them, so a change to an entity needs a new migration (`V3__...sql`).
- Don't put JPA annotations on pattern classes (Milestone 2). Use separate entity classes plus a mapper.
- Each pattern class gets a short Javadoc naming the pattern and its role (for example "Decorator pattern: concrete decorator").
- The shared interfaces listed in `internal/contracts/interfaces.md` are contracts between teammates: you may **add** methods, but don't rename or remove existing ones without a team heads-up. Keep owner names and team notes out of the code itself, since `code/` is what gets submitted.

## Startup demo

Each person adds a class in `demo/` implementing `PatternDemo`, annotated `@Component` and `@Order(n)`. Order values: menu 10, orders 20, kitchen 30, pricing, payment and checkout 40. Demos call `RestaurantFacade`, not domain classes directly, wherever possible.

## Git workflow

- Branch per feature: `feature/<area>-<short-name>`, e.g. `feature/order-builder`.
- `dev` is the default branch: branch from `dev` and open a pull request into `dev`; one teammate reviews before merging. Never push straight to `dev` or `main`. `main` only changes when a milestone is ready to submit (`dev` merges into `main`).
- Run `mvnw test` (and `npm run build` if you touched the frontend) before opening a PR.
- Add a line to `docs/CHANGELOG.md` whenever a class, interface, or endpoint changes shape.

## Running locally

- Backend: `cd code/backend` then `mvnw.cmd spring-boot:run` (Windows) or `./mvnw spring-boot:run`.
- Frontend: `cd code/frontend`, `npm install`, `npm run dev`, open http://localhost:5173.
- Tests: `mvnw.cmd test` in `code/backend`.
- Milestone 1 PDF: `python internal/m1-doc/build_m1_pdf.py` (needs `pip install reportlab`), writes to `milestones/m1/`.
- Milestone 2 PDF: `python internal/m2-doc/build_m2_pdf.py`, writes to `milestones/m2/`. Amber boxes in it mark sections still to be filled in. `python internal/m2-doc/export_uml.py` regenerates the diagrams in `docs/uml`.
