# Changelog

Running log of design and code changes. Milestone 2 asks for "what changed since Milestone 1", so add a line whenever a class, interface, or endpoint changes shape.

## Milestone 2

- Database: H2 in memory under a default `dev` profile, through Spring Data JPA. New `persistence/jpa` package with entities (`MenuCategoryEntity`, `MenuItemEntity`, `OrderEntity`, `OrderLineEntity`), mappers that rebuild the Composite menu and decorated order items, and `JpaMenuRepository` / `JpaOrderRepository` (marked `@Primary`) implementing the existing repository interfaces. The menu is seeded into the database on first use. Orders read back from the database are fresh objects, so changes to an order must be saved again.
- Order State (Sakshi, Milestone 2): `PlacedState`, `PreparingState`, `ReadyState`, `ServedState`, `PaidState`, `CancelledState` implementing `OrderState`; `Order` gains `getState()`, `advance()`, `cancel()`, `transitionTo()` and `restoreState()`, plus `OrderStates.fromName()`. Cancel is allowed until an order is served. `RestaurantFacade.advanceOrder(orderId)` (a PLACED order must be in the kitchen first) saves the order after each move. New endpoint `POST /api/orders/{orderId}/advance` (404 unknown, 409 with `ErrorResponse` for a forbidden move); order responses now include `status`. `OrderEntity` gains a `status` column and `OrderEntity.update(...)` takes the status; `OrderEntityMapper` restores the state on load. `OrderPatternDemo` shows the lifecycle.
- Waiter POS page (Sakshi): React `WaiterPage` to pick a table, add dishes with add-on toggles and a running total, place the order, send it to the kitchen, and move it through its statuses. New endpoint `GET /api/orders/add-ons` (`AddOnResponse`: code, label, price) backed by `RestaurantFacade.getAddOns()`; `AddOn` gains `getLabel()` and `getPrice()`, and each add-on decorator a `LABEL` constant. The API client now surfaces `{ "error": ... }` messages from the backend.

## Milestone 1

- Renamed the base package from `edu.neu.csye6300` to `com.group4bistro` and the entry point from `Driver` to `BistroApplication`; Maven coordinates are now `com.group4bistro:bistro-backend`. The demo switch is `bistro.demo.enabled`.

- Final pattern plan: two patterns per member in Milestone 1 (Composite, Factory Method, Builder, Decorator, Command, Observer, Strategy, Adapter) and one each in Milestone 2 (Facade, State, Singleton, Template Method). Menu State and Prototype are now stretch goals.

- Rebalanced patterns to three per member. Singleton moves from the menu factories to the Kitchen (Ganesh); the item factories are now plain Factory Method creators. Added the OrderState shared contract.

- Project skeleton: Spring Boot 4.1 backend (Java 21) and React 19 + Vite 8 frontend, with a Vite proxy for `/api`.
- Menu subsystem: Composite menu tree (`MenuComponent`, `MenuCategory`, `MenuItem`), Factory Method with one factory per item type, `MenuSeeder`, `GET /api/menu` and `GET /api/menu/items/{id}`.
- `RestaurantFacade` as the single entry point; `MenuRepository` interface with an in-memory implementation (database deferred to Milestone 2).
- Shared contracts for teammates: `OrderItem`, `Order`, `OrderCommand`, `OrderObserver`, `OrderEvent`, `PricingStrategy`, `PaymentProcessor`, `PaymentResult`.
- Startup console demo framework (`PatternDemo`, `PatternDemoRunner`) with the menu demo.
- Order subsystem (Sakshi): Decorator add-ons (`BaseOrderItem`, abstract `AddOnDecorator`, `ExtraCheese` $1.50, `MakeItCombo` $4.50, `ExtraSpicy` $0.75) with an `AddOn` enum mapping API codes to decorators; Builder (`OrderBuilder`, ids from `ORD-1001`). `OrderRepository` with an in-memory implementation. `RestaurantFacade` gains `placeOrder(table, customer, notes, List<OrderLine>)` and `findOrder(orderId)`, and its constructor now also takes an `OrderRepository`. New endpoints `POST /api/orders` and `GET /api/orders/{orderId}`. Order demo at `@Order(20)`.
- Kitchen subsystem: Command with `Kitchen` as both invoker (pending queue, history stack for undo) and receiver (ticket list), plus `SendToKitchenCommand` and `CancelOrderCommand`.
- Kitchen Observer: `Kitchen` as the subject, with `KitchenDisplay` and `WaiterNotifier` as observers. `OrderEvent` gains `SEND_UNDONE` and `CANCEL_UNDONE`.
- `RestaurantFacade` gains `sendToKitchen(Order)`, `cancelOrder(orderId)`, `undoLastCommand()` and `getKitchenQueue()`; `sendToKitchen(orderId)` follows once orders are stored.
- `RestaurantFacade.sendToKitchen(orderId)` looks a placed order up and sends it; new endpoint `POST /api/kitchen/orders/{orderId}/send` (404 unknown order, 409 already in the kitchen).
- Kitchen API: `KitchenController` with `GET /api/kitchen/queue`, `POST /api/kitchen/orders/{orderId}/cancel` and `POST /api/kitchen/undo`, mapped by `KitchenMapper` to `KitchenQueueResponse` and `KitchenTicketResponse`.
- Startup console demo: `KitchenPatternDemo` at `@Order(30)`.
- Pricing and payment (Thejashvi): Strategy with `RegularPricing`, `HappyHourPricing` (20% off) and `StudentDiscountPricing` (10% off); Adapter with `LegacyPosTerminal` (cents and status codes) behind `PosTerminalAdapter`. `RestaurantFacade` gains `getPricingStrategies()` and `checkout(Order, pricingStrategyKey)` returning a new `CheckoutResult`; `checkout(orderId, ...)` follows once orders are stored. New endpoint `GET /api/pricing/strategies`. `PaymentPatternDemo` at `@Order(40)`.
- Moved `docs/` out of `code/` to the repo root, and removed owner names and team-coordination notes from the code and UI, so `code/` holds only what gets submitted.
