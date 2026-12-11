# Implementation plan

Group 4: Sujay Sanakka Nagarajappa, Sakshi Deelip Sawant, Ganesh Kishor Shetty, Thejashvi Venugopal.

Every member owns three design patterns: two in Milestone 1 and one in Milestone 2, twelve in total.

| Member | Milestone 1 | Milestone 2 |
|---|---|---|
| Sujay | Composite, Factory Method | Facade |
| Sakshi | Builder, Decorator | State |
| Ganesh | Command, Observer | Singleton |
| Thejashvi | Strategy, Adapter | Template Method |

## Milestone 1 (about 40%)

Submission: one zip named `Group4_Milestone1.zip`, uploaded by Sujay. It contains `milestones/m1/Group4_Milestone1_Document.pdf` and the `code/` folder (without `node_modules`, `target`, or `dist`). 20-point deduction if late or submitted incorrectly.

### Sujay: menu and skeleton (Composite, Factory Method)

- [x] Spring Boot backend and React + Vite frontend skeleton, Vite proxy for `/api`
- [x] Composite menu tree: `MenuComponent`, `MenuCategory`, `MenuItem`
- [x] Factory Method: `MenuItemFactory` plus `StarterFactory`, `MainCourseFactory`, `DessertFactory`, `BeverageFactory` and products `Starter`, `MainCourse`, `Dessert`, `Beverage`
- [x] `MenuSeeder`, `MenuRepository` and `InMemoryMenuRepository`
- [x] `RestaurantFacade` foundation (a basic facade now; completed as the Facade pattern in Milestone 2)
- [x] `GET /api/menu`, `GET /api/menu/items/{itemId}`
- [x] Startup demo framework (`PatternDemo`, `PatternDemoRunner`) and `MenuPatternDemo`
- [x] React menu page rendering the tree, placeholder pages for teammates
- [x] Shared contracts for everyone (see `contracts/interfaces.md`)
- [x] README, unit tests for the menu
- [x] Milestone 1 document and PDF build (`internal/m1-doc/`)
- [x] Merge teammates' snippets into the document, rebuild the PDF
- [ ] Build the final zip and submit

### Sakshi: orders (Builder, Decorator)

- [x] `BaseOrderItem` implements `OrderItem`, wraps a `MenuItem`
- [x] `AddOnDecorator` (abstract, implements `OrderItem`, holds a wrapped `OrderItem`) with `ExtraCheese`, `MakeItCombo`, `ExtraSpicy`
- [x] `OrderBuilder`: `forTable(int)`, `customer(String)`, `addItem(OrderItem)`, `notes(String)`, `build()` with validation (at least one item, table number > 0); generates ids like `ORD-1001`
- [x] `OrderRepository` interface + `InMemoryOrderRepository` in `persistence/`
- [x] Facade: `placeOrder(...)` and `findOrder(orderId)`
- [x] `OrderController`: `POST /api/orders`, `GET /api/orders/{orderId}` (see `contracts/api-contract.md`)
- [x] `OrderPatternDemo` (`@Order(20)`)
- [x] Doc: Builder and Decorator snippets

### Ganesh: kitchen (Command, Observer)

- [x] `Kitchen` acting as the invoker: a queue of `OrderCommand`s and a history stack for undo (it becomes a Singleton in Milestone 2, so keep it easy to convert: one place creates it)
- [x] `SendToKitchenCommand`, `CancelOrderCommand` implementing `OrderCommand`
- [x] Observer subject logic in `Kitchen` (attach, detach, notify) and `KitchenDisplay`, `WaiterNotifier` implementing `OrderObserver`
- [x] Facade: `sendToKitchen(orderId)`, `cancelOrder(orderId)`, `undoLastCommand()` (send by id merged in PR #2)
- [x] Optional for Milestone 1: kitchen endpoints from `contracts/api-contract.md`
- [x] `KitchenPatternDemo` (`@Order(30)`). Until Sakshi's builder lands, build test orders with the `Order` constructor directly.
- [x] Doc: problem statement and functionality review, Command and Observer snippets

### Thejashvi: pricing and payment (Strategy, Adapter)

- [x] `RegularPricing`, `HappyHourPricing`, `StudentDiscountPricing` implementing `PricingStrategy`
- [x] `LegacyPosTerminal` (adaptee with an awkward API, e.g. amounts in cents and a status code) and `PosTerminalAdapter` (IS-A `PaymentProcessor`, HAS-A `LegacyPosTerminal`)
- [ ] Facade: `checkout(orderId, strategyName)` returning the amount due and a `PaymentResult`
- [ ] Optional for Milestone 1: checkout endpoints from `contracts/api-contract.md`
- [x] `PaymentPatternDemo` (`@Order(40)`)
- [x] Doc: Strategy and Adapter snippets
- [ ] Fresh-machine check: unzip the final zip and follow the README exactly

## Milestone 2 (about 80%)

> **Status: draft for team review.** The Milestone 2 requirements are in `reference/project-requirements.md`: a zip named `Group4_Milestone2.zip` with the Milestone 2 PDF and the updated `code/` folder. Items under "Open decisions" need a team answer before the related work starts.

Each member adds their third pattern, plus the bulk of the full-stack work: database, React pages, login, and live kitchen updates.

### How we work in Milestone 2

- `dev` is the default branch. Branch from `dev` (`feature/<area>-<short-name>`), open a PR into `dev`, and get one teammate's review before merging.
- `main` only changes when Milestone 2 is ready to submit (`dev` merges into `main`).
- Every PR keeps `mvnw test` green and adds a line to `docs/CHANGELOG.md` if a class, interface, or endpoint changes shape. That changelog becomes the "what changed since Milestone 1" section.
- Shared contracts first: add new endpoints to `internal/contracts/api-contract.md` and new interfaces to `internal/contracts/interfaces.md` in the same PR (or before) so others can build against them.

### Carried over from Milestone 1 (finish these first)

- [x] **Thejashvi:** `checkout(orderId, pricingStrategyKey)` on the facade, using `findOrder`, plus `POST /api/checkout` (done as `checkout(orderId, orderType, pricingStrategyKey)` with the Template Method)
- [x] **Thejashvi:** unit tests for the three pricing strategies and the POS adapter (approved, declined over the limit, cents conversion)
- [x] **Ganesh:** tidy `Kitchen.java` (duplicated Javadoc line, indentation) and the PR #2 nits (Javadoc indentation, facade import order, `assertFalse`, final newline)
- [x] **Sujay:** docs for the new send endpoint: `code/README.md` API table, root README status, `docs/architecture.md`
- [x] **Team:** startup demo orders in the live kitchen queue: decided to keep them (see "Open decisions")

### Sujay: Facade + database

- [x] Complete `RestaurantFacade` as the Facade pattern: every controller and the React app go through it, and it owns the cross-subsystem flows (placing an order, moving it through its states, sending it to the kitchen, checking out). Feature owners add their methods; Sujay reviews every facade change to keep it coherent
- [x] Database: H2 with Spring Data JPA. Separate entity classes (`MenuItemEntity`, `MenuCategoryEntity`, `OrderEntity`, `OrderLineEntity` storing add-on codes) and mappers that rebuild the Composite menu and the decorated order items. No JPA annotations on pattern classes
- [x] `JpaMenuRepository` and `JpaOrderRepository` implementing the existing `MenuRepository` and `OrderRepository` interfaces, so nothing above `persistence/` changes. Seed the menu only when the database is empty
- [ ] PostgreSQL on Supabase as a second profile, with the connection details read from environment variables (never committed). H2 stays the default so the submitted code runs with no setup
- [x] ER diagram (`docs/architecture.md`, Database section); still to be added to the Milestone 2 document
- [x] Keep the UML in sync as patterns land: switch the dashed Milestone 2 boxes to solid, add new classes
- [x] Milestone 2 document build set up in `internal/m2-doc/` (a copy of the Milestone 1 document, extended with the new sections and the ER diagram)
- [x] Facade section and snippet in the Milestone 2 document; final README pass
- [ ] Submission zip `Group4_Milestone2.zip`, once Sakshi's document sections are in and the open issues below are fixed

### Sakshi: State + waiter POS

- [x] `PlacedState`, `PreparingState`, `ReadyState`, `ServedState`, `PaidState`, `CancelledState` implementing `OrderState` (contract already in place). `Order` holds its current state and delegates `advance()` and `cancel()` to it; an invalid move throws `IllegalStateException`
- [x] `POST /api/orders/{orderId}/advance` (409 for an invalid move) and `status` in every order response, as already described in `api-contract.md`
- [x] With Ganesh: `CancelOrderCommand` calls `order.cancel()`, so the state decides whether a cancel is allowed; new `OrderEvent` values for the lifecycle so the kitchen display reacts to status changes
- [x] With Sujay: order status stored by the order mapper and restored as the right state class. Orders read from the database are fresh objects, so after `advance()` or `cancel()` the facade must save the order again
- [x] Waiter POS page: pick a table, add dishes with add-ons, see the running total, place the order, send it to the kitchen, advance its status
- [x] Tests for every valid and invalid transition

### Ganesh: Singleton + live kitchen

- [x] `Kitchen` becomes a Singleton: private constructor, `getInstance()`, and the facade gets it from there
- [x] Server-Sent Events: a new `OrderObserver` that pushes each `OrderEvent` to connected browsers, plus `GET /api/kitchen/stream` (add it to `api-contract.md`). Spring code stays in `config/` or `api/`, not `domain/`
- [x] Kitchen display page: live queue that updates on its own over SSE, with cancel and undo buttons
- [x] Tests for the Singleton and the stream observer

### Thejashvi: Template Method + login

- [x] `domain/checkout`: abstract `CheckoutProcess` with a `public final` `checkout(order, pricingStrategy)` that always runs the same steps (subtotal, apply the pricing strategy, add the order-type charge, pay through the `PaymentProcessor`, build a receipt). `DineInCheckout` and `TakeoutCheckout` override only the steps that differ
- [x] `POST /api/checkout` takes an `orderType`; a successful payment moves the order to Paid (needs Sakshi's State). Also `GET /api/checkout/order-types` for the checkout page
- [x] Login with Spring Security and staff roles; an `AuthorizedCommand` decorator around kitchen commands so only allowed roles can run them (coordinate with Ganesh). Propose the auth endpoints in `api-contract.md` first
- [x] Login and checkout pages
- [x] Tests for both checkout flows (`CheckoutProcessTests`, `RestaurantFacadeCheckoutTests`) and for role checks (`AuthorizedCommandTests`, `RestaurantFacadeRoleTests`, `SecurityCurrentStaffTests`)

### Open issues found in the Milestone 2 review

- [x] **Paid without paying:** `POST /api/orders/{orderId}/advance` moves a SERVED order to PAID for anyone signed in (the chef included), skipping checkout. Only checkout should be able to mark an order PAID. Touches Sakshi's State code and Thejashvi's checkout
- [x] **Waiter page refresh broken:** `GET /api/kitchen/queue` was removed in PR #8 when the live stream replaced it, but the waiter POS page still calls it (`getKitchenQueue` in `api/client.js`), so its order refresh fails. Either restore the endpoint or switch the waiter page to the stream; then update `code/README.md` and `api-contract.md` to match

- [x] **Waiter page lost its orders:** the page only remembered orders placed in that visit, so after switching tabs or signing in as someone else a READY order could not be served, and it never refreshed by itself. Fixed with `GET /api/orders` (open orders) loaded when the page opens and refreshed on every live kitchen event

### Everyone

- [x] Update your `PatternDemo` for the new pattern
- [x] Your sections in the Milestone 2 document: your third pattern with a code snippet, your Milestone 2 functionalities, your changes since Milestone 1, and your contributions cell. In `internal/m2-doc/build_m2_pdf.py`, replace the `pending_note=...` for your pattern with your snippet, and replace the "To be added" text with yours; then run `python internal/m2-doc/build_m2_pdf.py` (writes `milestones/m2/Group4_Milestone2_Document.pdf`)
- [x] Keep owner names and team notes out of `code/` (it's what gets submitted)

### Suggested order

1. Carried-over items, then the four patterns in parallel. The database layer runs alongside, since it sits behind the existing repository interfaces.
2. Integration: State with the kitchen (cancel, status events) and with checkout (Paid); the Singleton kitchen behind the facade.
3. React pages on top of the finished endpoints, then login across the pages.
4. Docs, UML, and the Milestone 2 document last, from `docs/CHANGELOG.md`.

### Open decisions (need a team answer)

- ~~**Singleton in tests:**~~ Decided: `Kitchen.reset()` empties the queue, history and tickets; tests that check the kitchen call it in `@BeforeEach`.
- ~~**Login:**~~ Proposed by Thejashvi and built: roles `WAITER`, `CHEF`, `MANAGER`; session login (cookie) rather than tokens. See `contracts/api-contract.md`, "Sign-in". Team to confirm.
- ~~**Database:**~~ Decided: H2 in memory for development (default `dev` profile); PostgreSQL on Supabase later as a second profile.
- ~~**Demo orders in the live API:**~~ Decided: the startup demo keeps sharing the live facade, so its orders stay in the API.
- **React navigation:** keep the simple tabs, or add a router with real page URLs?
- **Due date** for Milestone 2, so the order above can be given dates.

## Final submission

Cleanup, final UML matching the code, presentation slides (each person presents their own three patterns), demo script. Stretch goals if time allows: lunch and dinner menus (State), daily specials (Prototype), table reservations.
