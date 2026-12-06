# Group 4 Bistro: Restaurant Ordering System

CSYE 6300 Software Design Patterns, Fall 2026, final project.

A restaurant ordering system built to show object-oriented design patterns working together: a menu that is a tree of categories and dishes, orders built step by step with add-ons, a kitchen queue, flexible pricing, and payments through a legacy POS terminal.

## Team (Group 4)

| Member | Area | Milestone 1 patterns | Milestone 2 pattern |
|---|---|---|---|
| Sujay Sanakka Nagarajappa | Menu, project skeleton, facade | Composite, Factory Method | Facade |
| Sakshi Deelip Sawant | Orders | Builder, Decorator | State |
| Ganesh Kishor Shetty | Kitchen | Command, Observer | Singleton |
| Thejashvi Venugopal | Pricing, payment, checkout | Strategy, Adapter | Template Method |

## Tech stack

- Backend: Java 21, Spring Boot 4.1 (Spring Web MVC), Maven (wrapper included)
- Frontend: React 19, Vite 8
- Storage: H2 database running inside the app, through Spring Data JPA. It runs in memory, so every start begins with a fresh, reseeded menu, and nothing needs installing

## Prerequisites

- JDK 21 or newer (`java -version`). Maven does **not** need to be installed; the project ships with the Maven wrapper.
- Node.js 20.19+ or 22.12+ (`node -v`), with npm.
- If the wrapper reports that `JAVA_HOME` is not set, point it at your JDK folder first, for example on Windows PowerShell: `$env:JAVA_HOME = "C:\path\to\jdk"`.

## Running the project

You need two terminals: one for the backend, one for the frontend.

**Backend** (runs on http://localhost:8080)

```bash
cd backend
./mvnw spring-boot:run        # macOS / Linux
mvnw.cmd spring-boot:run      # Windows
```

The first run downloads Maven and the dependencies, so it takes a minute or two. Once the app starts, the console prints a walkthrough of every design pattern implemented so far, then keeps the REST API running. Stop it with `Ctrl + C`.

**Frontend** (runs on http://localhost:5173)

```bash
cd frontend
npm install
npm run dev
```

Open http://localhost:5173. The frontend forwards `/api` requests to the backend, so start the backend first.

**Tests**

```bash
cd backend
./mvnw test                   # macOS / Linux
mvnw.cmd test                 # Windows
```

## API (Milestone 1)

| Method | Path | Description |
|---|---|---|
| GET | `/api/menu` | Full menu as a tree of categories and items |
| GET | `/api/menu/items/{itemId}` | One menu item, e.g. `/api/menu/items/M204`; 404 if not found |
| POST | `/api/orders` | Place an order for a table, with add-ons (`EXTRA_CHEESE`, `MAKE_IT_COMBO`, `EXTRA_SPICY`); 201 with the order, 400 for bad input |
| GET | `/api/orders/{orderId}` | One order, e.g. `/api/orders/ORD-1001`; 404 if not found |
| GET | `/api/kitchen/queue` | Orders currently in the kitchen |
| POST | `/api/kitchen/orders/{orderId}/send` | Send a placed order to the kitchen; 404 if the order doesn't exist, 409 if it's already in the kitchen |
| POST | `/api/kitchen/orders/{orderId}/cancel` | Cancel an order in the kitchen; 404 if it isn't there |
| POST | `/api/kitchen/undo` | Undo the most recent kitchen command |
| GET | `/api/pricing/strategies` | Available pricing strategies: regular, happy hour, student |

Example order (macOS / Linux shell):

```bash
curl -X POST http://localhost:8080/api/orders \
  -H "Content-Type: application/json" \
  -d '{"tableNumber":5,"customerName":"Alex","items":[{"menuItemId":"M203","addOns":["EXTRA_CHEESE","MAKE_IT_COMBO"]}]}'
```

## Design patterns

| Pattern | Where | Milestone |
|---|---|---|
| Composite | `domain/menu`: `MenuComponent`, `MenuCategory`, `MenuItem` | 1 |
| Factory Method | `domain/menu`: `MenuItemFactory` and one factory per item type | 1 |
| Builder | `domain/order`: `OrderBuilder` | 1 |
| Decorator | `domain/order`: `AddOnDecorator` with `ExtraCheese`, `MakeItCombo`, `ExtraSpicy` | 1 |
| Command | `domain/kitchen`: `Kitchen`, `SendToKitchenCommand`, `CancelOrderCommand` | 1 |
| Observer | `domain/kitchen`: `Kitchen`, `KitchenDisplay`, `WaiterNotifier` | 1 |
| Strategy | `domain/pricing`: `RegularPricing`, `HappyHourPricing`, `StudentDiscountPricing` | 1 |
| Adapter | `domain/payment`: `PosTerminalAdapter` wrapping `LegacyPosTerminal` | 1 |
| Facade | `facade/RestaurantFacade` | 2 |
| State | `domain/order` (order lifecycle) | 2 |
| Singleton | `domain/kitchen` (`Kitchen`) | 2 |
| Template Method | `domain/checkout` (dine-in and takeout checkout) | 2 |

## Project structure

```
backend/src/main/java/com/group4bistro/
  BistroApplication.java   entry point (only class with main)
  api/                 REST controllers and response objects
  facade/              RestaurantFacade, the single entry point
  domain/              all design patterns, plain Java with no Spring
    menu/  order/  kitchen/  pricing/  payment/
  persistence/         storage interfaces and implementations
  demo/                startup console demo
frontend/src/
  pages/  components/  api/
```
