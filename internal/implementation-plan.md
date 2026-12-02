# Implementation plan

Group 4: Sujay Sanakka Nagarajappa, Sakshi Deelip Sawant, Ganesh Kishor Shetty, Thejashvi Venugopal.

Every member owns three design patterns in Milestone 1, twelve in total.

| Member | Milestone 1 patterns |
|---|---|
| Sujay | Composite, Factory Method, Facade |
| Sakshi | Builder, Decorator, State |
| Ganesh | Command, Observer, Singleton |
| Thejashvi | Strategy, Adapter, Template Method |

## Milestone 1 (about 40%)

Submission: one zip named `Group4_Milestone1.zip`, uploaded by Sujay. It contains the Milestone 1 PDF and the `code/` folder (without `node_modules`, `target`, or `dist`). 20-point deduction if late or submitted incorrectly.

### Sujay: menu, skeleton, facade (Composite, Factory Method, Facade)

- [x] Spring Boot backend and React + Vite frontend skeleton, Vite proxy for `/api`
- [x] Composite menu tree: `MenuComponent`, `MenuCategory`, `MenuItem`
- [x] Factory Method: `MenuItemFactory` plus `StarterFactory`, `MainCourseFactory`, `DessertFactory`, `BeverageFactory` and products `Starter`, `MainCourse`, `Dessert`, `Beverage`
- [x] `MenuSeeder`, `MenuRepository` and `InMemoryMenuRepository`
- [x] `RestaurantFacade` with menu methods
- [x] `GET /api/menu`, `GET /api/menu/items/{itemId}`
- [x] Startup demo framework (`PatternDemo`, `PatternDemoRunner`) and `MenuPatternDemo`
- [x] React menu page rendering the tree, placeholder pages for teammates
- [x] Shared contracts for everyone (see `contracts/interfaces.md`)
- [x] README, unit tests for the menu
- [x] Milestone 1 document draft and PDF build (`internal/m1-doc/`)
- [ ] Merge teammates' snippets into the document, rebuild the PDF
- [ ] Build the final zip and submit

### Sakshi: orders (Builder, Decorator, State)

- [ ] `BaseOrderItem` implements `OrderItem`, wraps a `MenuItem`
- [ ] `AddOnDecorator` (abstract, implements `OrderItem`, holds a wrapped `OrderItem`) with `ExtraCheese`, `MakeItCombo`, `ExtraSpicy`
- [ ] `OrderBuilder`: `forTable(int)`, `customer(String)`, `addItem(OrderItem)`, `notes(String)`, `build()` with validation (at least one item, table number > 0); generates ids like `ORD-1001`
- [ ] State: `PlacedState`, `PreparingState`, `ReadyState`, `ServedState`, `PaidState`, `CancelledState` implementing `OrderState`. `Order` holds its current state and delegates `advance()` and `cancel()` to it. An invalid move (cancel after served, advance after paid) throws `IllegalStateException`
- [ ] `OrderRepository` interface + `InMemoryOrderRepository` in `persistence/`
- [ ] Facade: `placeOrder(...)`, `findOrder(orderId)`, `advanceOrder(orderId)`
- [ ] `OrderController`: `POST /api/orders`, `GET /api/orders/{orderId}`, `POST /api/orders/{orderId}/advance` (see `contracts/api-contract.md`)
- [ ] `OrderPatternDemo` (`@Order(20)`), including one rejected invalid move
- [ ] Doc: Builder, Decorator, and State snippets

### Ganesh: kitchen (Command, Observer, Singleton)

- [ ] `Kitchen` as a Singleton (private constructor, `getInstance()`), acting as the invoker: a queue of `OrderCommand`s and a history stack for undo
- [ ] `SendToKitchenCommand`, `CancelOrderCommand` implementing `OrderCommand`. `CancelOrderCommand` calls `order.cancel()`, so Sakshi's State decides whether the cancel is allowed
- [ ] Observer subject logic in `Kitchen` (attach, detach, notify) and `KitchenDisplay`, `WaiterNotifier` implementing `OrderObserver`
- [ ] Facade: `sendToKitchen(orderId)`, `cancelOrder(orderId)`, `undoLastCommand()`
- [ ] Optional for Milestone 1: kitchen endpoints from `contracts/api-contract.md`
- [ ] `KitchenPatternDemo` (`@Order(30)`), showing that `Kitchen.getInstance()` always returns the same kitchen. Until Sakshi's builder lands, build test orders with the `Order` constructor directly.
- [ ] Doc: problem statement review, implemented and planned functionality review, Command, Observer, and Singleton snippets

### Thejashvi: pricing, payment, checkout (Strategy, Adapter, Template Method)

- [ ] `RegularPricing`, `HappyHourPricing`, `StudentDiscountPricing` implementing `PricingStrategy`
- [ ] `LegacyPosTerminal` (adaptee with an awkward API, e.g. amounts in cents and a status code) and `PosTerminalAdapter` (IS-A `PaymentProcessor`, HAS-A `LegacyPosTerminal`)
- [ ] Template Method in a new `domain/checkout` package: abstract `CheckoutProcess` with a `public final` `checkout(order, pricingStrategy)` that always runs the same steps (subtotal, apply the pricing strategy, add order-type charges, pay through the `PaymentProcessor`, build a receipt). `DineInCheckout` and `TakeoutCheckout` override only the steps that differ, e.g. a service charge for dine-in and a packaging fee for takeout
- [ ] Facade: `checkout(orderId, orderType, strategyName)` returning the amounts and a `PaymentResult`
- [ ] Optional for Milestone 1: checkout endpoints from `contracts/api-contract.md`
- [ ] `CheckoutPatternDemo` (`@Order(40)`)
- [ ] Doc: Strategy, Adapter, and Template Method snippets
- [ ] Fresh-machine check: unzip the final zip and follow the README exactly

## Milestone 2 (about 80%)

- Sujay: Menu State (lunch and dinner menus), Prototype daily specials, full facade, database setup (H2, JPA entities and mappers)
- Sakshi: order persistence, waiter POS page
- Ganesh: Server-Sent Events live updates (one more observer), kitchen display page
- Thejashvi: login with Spring Security, `AuthorizedCommand` decorator for role permissions, login and checkout pages
- Everyone: "what changed since Milestone 1" section, driven by `code/docs/CHANGELOG.md`

## Final submission

Cleanup, final UML matching the code, presentation slides (each person presents their own three patterns), demo script. Stretch goals if time allows: reservations with table State, inventory with low-stock Observers.
