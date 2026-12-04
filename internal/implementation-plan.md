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
- [ ] Facade: `sendToKitchen(orderId)`, `cancelOrder(orderId)`, `undoLastCommand()`
- [x] Optional for Milestone 1: kitchen endpoints from `contracts/api-contract.md`
- [x] `KitchenPatternDemo` (`@Order(30)`). Until Sakshi's builder lands, build test orders with the `Order` constructor directly.
- [ ] Doc: problem statement and functionality review, Command and Observer snippets

### Thejashvi: pricing and payment (Strategy, Adapter)

- [x] `RegularPricing`, `HappyHourPricing`, `StudentDiscountPricing` implementing `PricingStrategy`
- [x] `LegacyPosTerminal` (adaptee with an awkward API, e.g. amounts in cents and a status code) and `PosTerminalAdapter` (IS-A `PaymentProcessor`, HAS-A `LegacyPosTerminal`)
- [ ] Facade: `checkout(orderId, strategyName)` returning the amount due and a `PaymentResult`
- [ ] Optional for Milestone 1: checkout endpoints from `contracts/api-contract.md`
- [x] `PaymentPatternDemo` (`@Order(40)`)
- [x] Doc: Strategy and Adapter snippets
- [ ] Fresh-machine check: unzip the final zip and follow the README exactly

## Milestone 2 (about 80%)

Each member adds their third pattern, plus the bulk of the full-stack work.

### Sujay: Facade

- [ ] Complete `RestaurantFacade`: send to kitchen and checkout by order id, and every Milestone 2 feature behind it, so controllers and the React app only ever talk to it
- [ ] Database setup: H2, Spring Data JPA, entity classes and mappers (no JPA annotations on pattern classes)

### Sakshi: State

- [ ] `PlacedState`, `PreparingState`, `ReadyState`, `ServedState`, `PaidState`, `CancelledState` implementing `OrderState` (contract already in place). `Order` holds its current state and delegates `advance()` and `cancel()` to it. An invalid move (cancel after served, advance after paid) throws `IllegalStateException`
- [ ] `POST /api/orders/{orderId}/advance`; `CancelOrderCommand` now calls `order.cancel()`
- [ ] Order persistence, waiter POS page

### Ganesh: Singleton

- [ ] `Kitchen` becomes a Singleton: private constructor, `getInstance()`, every caller goes through it
- [ ] Server-Sent Events live updates (one more observer), kitchen display page

### Thejashvi: Template Method

- [ ] `domain/checkout`: abstract `CheckoutProcess` with a `public final` `checkout(order, pricingStrategy)` that always runs the same steps (subtotal, apply the pricing strategy, add the order-type charge, pay through the `PaymentProcessor`, build a receipt). `DineInCheckout` and `TakeoutCheckout` override only the steps that differ, e.g. a service charge for dine-in and a packaging fee for takeout
- [ ] `POST /api/checkout` takes an `orderType`
- [ ] Login with Spring Security, `AuthorizedCommand` decorator for role permissions, login and checkout pages

### Everyone

- [ ] "What changed since Milestone 1" section, driven by `code/docs/CHANGELOG.md`

## Final submission

Cleanup, final UML matching the code, presentation slides (each person presents their own three patterns), demo script. Stretch goals if time allows: lunch and dinner menus (State), daily specials (Prototype), table reservations.
