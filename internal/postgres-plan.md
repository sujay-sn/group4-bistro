# Plan: move from in-memory H2 to Postgres on Supabase

Today every run uses H2 in memory (`application-dev.properties`, `ddl-auto=create-drop`), so
every restart starts empty. The goal is to keep data in a free Supabase Postgres database,
**without** making Supabase required. Teammates, CI and the grader must still be able to run
`mvnw spring-boot:run` with no credentials and get the H2 demo exactly as now.

Branch: `feature/postgres`, from the latest `dev`.

## What already fits

- Storage sits behind `MenuRepository` and `OrderRepository`, and the JPA versions in
  `persistence/jpa` use separate entities and mappers. Nothing in `domain/` knows about the
  database, so switching database is configuration plus a few fixes, not a rewrite.
- The menu seeds only when its tables are empty (`JpaMenuRepository.getMenu`), so a persistent
  database is seeded once and then kept.
- The entities use plain types (String ids, int, double, Instant, an identity column on
  `order_line`), and all of them map cleanly to Postgres.

## What breaks once data survives a restart

These must be fixed before pointing at Supabase, or the first restart corrupts data.

### Order numbers restart at ORD-1001 (data loss)

`OrderBuilder` numbers orders from a static counter that starts at 1001 on every launch. After a
restart, the next new order is ORD-1001 again. `JpaOrderRepository.save` finds the existing
ORD-1001 row and **overwrites it** with the new order.

**Fix:** continue numbering from the database at startup.
- `OrderRepository` gains `int findHighestOrderNumber()`, returning 1000 when there are no
  orders. Adding a method is allowed by the contracts rule. The in-memory and JPA versions
  both implement it.
- `OrderBuilder` gains `public static void continueNumberingAfter(int lastNumber)`, plain Java
  with no Spring.
- A small startup component in `persistence/` calls it before the demos run, using an
  `ApplicationRunner` with an `@Order` lower than the demo runner.
- Test: save ORD-1001 to ORD-1003, start numbering again, and the next build is ORD-1004.

### Kitchen tickets vanish on restart (orders get stuck)

The kitchen's rail, its sent times and its undo history live in memory in the `Kitchen`
singleton. After a restart the database still holds PREPARING and READY orders, but the Kitchen
screen shows none of them, so the chef can't see or move them. PLACED orders that had been sent
look unsent and need sending again.

**Fix:** store when an order was sent, and put open tickets back at startup.
- `OrderEntity` gains a nullable `sent_at` column. The facade saves it when an order is sent,
  and clears it when a send is undone.
- At startup, every order with a `sent_at` that is still PLACED, PREPARING or READY goes back on
  the rail, oldest first, keeping its original sent time. This needs a new
  `Kitchen.restoreTicket(order, sentAt)`, which adds the ticket without notifying observers or
  recording an undoable command.
- The undo history is not restored. After a restart there is nothing to undo, which is honest:
  undoing a command from a previous run would be surprising.
- Test: send an order and start cooking it, then simulate a restart (reset the kitchen and run
  the restore). The ticket is back as PREPARING with its original sent time.

### The startup demo adds orders on every run

The pattern demos place about five orders each time the app starts. With a persistent database
these pile up on the Floor and in Supabase forever.

**Fix:** the Postgres profile turns the demo off by default (`bistro.demo.enabled=false`).
Anyone who wants the console walkthrough against Postgres can turn it back on. The H2 profile
keeps it on, since that's the version the grader runs.

## Schema: Flyway, one schema for both databases

`create-drop` would wipe Supabase on every restart, and `update` changes the schema silently
with no record of it. Use Flyway instead:

- Add `spring-boot-starter-flyway` and `flyway-database-postgresql`.
- `src/main/resources/db/migration/V1__orders_and_menu.sql` creates `menu_category`,
  `menu_item`, `orders` and `order_line`, matching the current entities.
  `V2__order_sent_at.sql` adds the `sent_at` column.
- Set `spring.jpa.hibernate.ddl-auto=validate` in both profiles. Hibernate then refuses to
  start if an entity and the schema disagree, instead of drifting.
- H2 runs the same migrations in PostgreSQL compatibility mode
  (`jdbc:h2:mem:bistro;MODE=PostgreSQL;DATABASE_TO_LOWER=TRUE;DB_CLOSE_DELAY=-1`). One schema
  source is then checked by every `mvnw test`, not only when someone runs against Supabase.

## Supabase connection

**Which connection string.** Supabase offers three. Use the **Session pooler**: Project →
Connect → Session pooler.

| Option | Host:port | Why or why not |
|---|---|---|
| Direct connection | `db.<ref>.supabase.co:5432` | IPv6 only on the free plan; many home and campus networks can't reach it |
| **Session pooler** | `aws-0-<region>.pooler.supabase.com:5432` | Works over IPv4 and behaves like a normal Postgres connection. **Use this** |
| Transaction pooler | same host, `:6543` | Breaks JDBC's server-side prepared statements unless you add `prepareThreshold=0`; meant for serverless |

With the pooler, the username is `postgres.<project-ref>`, not just `postgres`.

**Settings, in a new `application-postgres.properties`:**

```properties
spring.datasource.url=${DB_URL}
spring.datasource.username=${DB_USERNAME}
spring.datasource.password=${DB_PASSWORD}
spring.datasource.hikari.maximum-pool-size=5
spring.jpa.hibernate.ddl-auto=validate
spring.jpa.properties.hibernate.default_schema=bistro
spring.flyway.schemas=bistro
spring.flyway.default-schema=bistro
bistro.demo.enabled=false
```

- `DB_URL` looks like
  `jdbc:postgresql://aws-0-<region>.pooler.supabase.com:5432/postgres?sslmode=require`.
  Supabase requires SSL.
- The pool stays small (5). The free plan limits how many clients the pooler accepts, and the
  app is single-user.
- Add the `org.postgresql:postgresql` driver, scope runtime.

**Turning it on.** The three DB variables plus `SPRING_PROFILES_ACTIVE=postgres` go in
`code/backend/.env`, which the backend already reads and git ignores. `.env.example` lists them,
empty. With no `.env`, the default stays `dev` with H2, unchanged.

**Keep the tables off Supabase's public API.** Supabase automatically exposes the `public`
schema through its REST API to anyone holding the project's anon key. Putting our tables in our
own schema, `bistro`, keeps them out of that API, with no row-level security to set up. They
still appear in Supabase's Table Editor, which is handy for showing the data.

**Free-plan behaviour to expect.** A free project pauses after about a week without activity.
The backend then fails to start with a connection error until you press Restore in the Supabase
dashboard. The README should say so.

## Tests

- Tests stay on H2 (now in PostgreSQL mode, with Flyway), so `mvnw test` still needs no network
  or credentials.
- New tests: order numbering continues after a restart, and kitchen tickets are restored with
  their sent time. The existing JPA tests then also check the Flyway schema through `validate`.
- Optional later: a Testcontainers test against a real Postgres. It needs Docker, so it's out of
  scope for now.
- Manual: point a `.env` at Supabase, start the app, place, send and cook an order, restart, and
  check the order and its kitchen ticket are both still there and that new orders keep counting
  up. Also look at the rows in Supabase's Table Editor.

## Docs

- README: a "Use Postgres (optional)" section covering where to find the Session pooler string,
  the `.env` lines, the paused-project note, and the reminder that H2 stays the default.
- `.env.example`: `SPRING_PROFILES_ACTIVE`, `DB_URL`, `DB_USERNAME` and `DB_PASSWORD`, with
  comments.
- CHANGELOG entry. In `internal/contracts/interfaces.md`, add
  `OrderRepository.findHighestOrderNumber`, `OrderBuilder.continueNumberingAfter` and
  `Kitchen.restoreTicket`.
- AGENTS.md: its "Running locally" and architecture lines say H2 in memory; add the Postgres
  profile. The Milestone 2 PDF describes H2 and is already submitted, so leave it.

## Order of work

- Flyway with V1 and H2 in PostgreSQL mode, with no change in behaviour. Tests must pass.
- Order numbering continued from the database, with its test.
- `sent_at`, the kitchen restore and V2, with their tests.
- The Postgres profile, the driver, the `.env.example` lines and the demo switch.
- Connect to Supabase and run the manual restart check.
- Docs, then a PR into `dev`.

## Ownership

- The persistence layer, profiles and Flyway are the persistence owner's area.
- `OrderBuilder.continueNumberingAfter` touches the Builder (orders).
- `Kitchen.restoreTicket` touches the Singleton and Command area (kitchen).
- Both are added methods only, but the PR should name those areas so their owners can review.

## What I need from you

- The Session pooler connection details from Supabase, which go in your local `.env` only and
  never into the repo or this chat: host, project ref, password.
- Whether the schema name `bistro` is fine.
