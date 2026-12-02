# Project idea

**Group 4 Bistro**, a restaurant ordering system for CSYE 6300.

Restaurants juggle a menu that changes by time of day, custom orders with extras, a kitchen working through a queue, different prices for different situations, and payment hardware with its own quirks. Our system models that flow end to end, and each part of it is solved with a design pattern from the course, so the patterns work together instead of sitting side by side.

## The demo story

A manager views the menu as a tree of categories and dishes. A waiter builds an order for a table, adding extra cheese or a combo. The order goes to the kitchen as a command, and the kitchen display and the waiter are notified. If it was a mistake, the command is undone. At checkout, the cashier picks dine-in or takeout and happy hour or a student discount, and the payment goes through an old POS terminal via an adapter. The order moves through its states the whole way, and the system refuses moves that make no sense, like cancelling a meal that was already served.

## Pattern map

| Area | Owner | Milestone 1 patterns | Milestone 2 pattern | Other Milestone 2 work |
|---|---|---|---|---|
| Menu and facade | Sujay | Composite, Factory Method | Facade | Database |
| Orders | Sakshi | Builder, Decorator | State (order lifecycle) | Order persistence, waiter POS page |
| Kitchen | Ganesh | Command, Observer | Singleton (`Kitchen`) | Live updates over SSE, kitchen display page |
| Pricing, payment, checkout | Thejashvi | Strategy, Adapter | Template Method (checkout flow) | Spring Security login, `AuthorizedCommand`, checkout page |

## Stretch goals (after Milestone 2)

Lunch and dinner menus (State), daily specials (Prototype), reservations with table State, inventory with low-stock Observers and Flyweight allergen info, third-party delivery orders through an Adapter.
