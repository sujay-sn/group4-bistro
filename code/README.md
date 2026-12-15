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
- Storage: Spring Data JPA, with the tables created by Flyway migrations. By default an H2 database runs inside the app, in memory, so every start begins fresh and nothing needs installing; optionally Postgres (for example a free Supabase project) keeps the data between runs (see "Use Postgres" below)
- Security: Spring Security session sign-in with staff roles (demo accounts below)
- Payments: a simulated legacy POS terminal, and optionally card payments through Stripe in test mode (see "Card payments" below)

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

Every screen has its own address, so you can open the kitchen on a second window or screen and watch it update live while you take orders in the first:

| Screen | Address | For |
|---|---|---|
| Menu | `#/menu` | Everyone (staff also see dish codes and item counts) |
| Take order | `#/order` | Waiter, manager: pick a table, tap dishes onto the ticket, add extras, send it to the kitchen |
| Floor | `#/floor` | Waiter, manager: every open order in a lane for its state; send, serve, check out |
| Kitchen | `#/kitchen` | Everyone signed in: the rail with waiting timers and notes, the pass, undo |
| Checkout | `#/checkout` or `#/checkout/ORD-1001` | Waiter, manager: the bill updates as you pick the order type and pricing, before you charge it at the POS terminal or by card |

When you move an order on (send it, start cooking, mark it ready or served, cancel, undo, or take payment), a small slip drops in at the top right once the server has done it: "Sent to the kitchen", "Started cooking", "Payment complete". It shows only on the screen that made the move, and links on to the next screen your role can open.

The browser tab shows the app's icon, an order ticket with a torn edge and an amber READY stamp, in the same colours as the screens.

The **Patterns** switch in the top bar (or the `P` key) labels each part of the screen with the design pattern behind it, for presenting the project.

**Signing in**

The menu is open to everyone; everything else needs a staff sign-in (use **Staff sign in** at the top right, then pick a role). Demo accounts:

| Username | Password | Can |
|---|---|---|
| `waiter` | `waiter123` | Take orders, send them to the kitchen, serve them, check out |
| `chef` | `chef123` | Start cooking, mark orders ready, cancel and undo kitchen orders |
| `manager` | `manager123` | Everything |

**Card payments (optional)**

Checkout always works through the simulated POS terminal. To also take cards through Stripe in test mode (no real money moves), set two keys from a free Stripe account (https://dashboard.stripe.com/test/apikeys) before starting the backend. Never commit them.

The simplest way: copy `backend/.env.example` to `backend/.env` and fill in both keys. The backend reads that file at startup, and git ignores it. Or set them as environment variables:

```bash
export STRIPE_SECRET_KEY=sk_test_...         # macOS / Linux
export STRIPE_PUBLISHABLE_KEY=pk_test_...
# Windows PowerShell: $env:STRIPE_SECRET_KEY = "sk_test_..." and $env:STRIPE_PUBLISHABLE_KEY = "pk_test_..."
```

Then the checkout page offers **Card** next to **POS terminal**. Use the test card `4242 4242 4242 4242` with any future date and any CVC; `4000 0000 0000 0002` shows a declined card. Live keys (`sk_live_...`) are refused.

**Use Postgres (optional)**

By default the backend uses an in-memory H2 database, which starts empty on every run. To keep orders between runs, point it at a Postgres database, for example a free [Supabase](https://supabase.com) project. In `backend/.env` (copied from `.env.example`) set:

```properties
DB_PROFILE=postgres
DB_URL=jdbc:postgresql://aws-0-<region>.pooler.supabase.com:5432/postgres?sslmode=require
DB_USERNAME=postgres.<project-ref>
DB_PASSWORD=<your database password>
```

- On Supabase, take the host from **Project > Connect > Session pooler**. The direct connection only works over IPv6 on the free plan. With the pooler, the username is `postgres.<project-ref>`.
- On the first run, Flyway creates a `bistro` schema with the tables, and the menu is seeded once. The tables then show up in Supabase's Table Editor. Using our own schema keeps them out of Supabase's public REST API.
- After a restart, orders are still there, new orders keep counting up, and orders that were in the kitchen go back on the rail with their original times. The kitchen's undo history starts empty.
- Run one backend per database. Order numbers come from the database, so two backends never give out the same one, but each backend keeps its own kitchen in memory: an order sent through one does not show on the other's kitchen screen. Each backend also keeps 5 connections open, and Supabase's free Session pooler allows 15 in all.
- The startup console demo is off with Postgres, because it would add orders on every run. Turn it on with `--bistro.demo.enabled=true`.
- A free Supabase project pauses after about a week without use. The backend then can't connect until you press **Restore** in the Supabase dashboard.
- Tests always use the in-memory database, whatever `.env` says.

**Tests**

```bash
cd backend
./mvnw test                   # macOS / Linux
mvnw.cmd test                 # Windows
```

## API

Everything except the menu and `/api/auth` needs a signed-in user (401 otherwise).

| Method | Path | Description |
|---|---|---|
| POST | `/api/auth/login` | Sign in with `{"username":"waiter","password":"waiter123"}`; sets a session cookie; 401 for a wrong password |
| POST | `/api/auth/logout` | Sign out |
| GET | `/api/auth/me` | The signed-in staff member and role; 401 if nobody is signed in |
| GET | `/api/menu` | Full menu as a tree of categories and items |
| GET | `/api/menu/items/{itemId}` | One menu item, e.g. `/api/menu/items/M204`; 404 if not found |
| POST | `/api/orders` | Place an order for a table, with add-ons (`EXTRA_CHEESE`, `MAKE_IT_COMBO`, `EXTRA_SPICY`); 201 with the order, 400 for bad input |
| GET | `/api/orders` | Every order still in progress (not PAID or CANCELLED), oldest first |
| GET | `/api/orders/{orderId}` | One order, e.g. `/api/orders/ORD-1001`; 404 if not found |
| GET | `/api/orders/add-ons` | The add-ons with their codes and prices |
| POST | `/api/orders/{orderId}/advance` | Move an order to its next status, up to SERVED (a served order becomes PAID only through checkout). Each order carries `nextStep` and `nextStepRoles`: the kitchen (chef, manager) starts cooking and marks ready, the floor (waiter, manager) serves. 404 for an unknown order, 403 with a reason when your role may not make this move, 409 with a reason when its current status doesn't allow the move (for example, before it has been sent to the kitchen) |
| GET | `/api/kitchen/queue` | Orders currently in the kitchen, with their notes, when each was sent, and each item's add-ons as separate lines |
| GET | `/api/kitchen/stream` | Live kitchen updates as Server-Sent Events, including when an order is paid; the first event carries the current queue |
| POST | `/api/kitchen/orders/{orderId}/send` | Send a placed order to the kitchen; 404 if the order doesn't exist, 409 with a reason if it's already in the kitchen or no longer placed |
| POST | `/api/kitchen/orders/{orderId}/cancel` | Cancel an order in the kitchen; 404 if it isn't there, 409 with a reason if its status doesn't allow a cancel |
| POST | `/api/kitchen/undo` | Undo the most recent kitchen command; 409 with a reason if it can no longer be undone |
| GET | `/api/pricing/strategies` | Available pricing strategies: regular, happy hour, student |
| GET | `/api/checkout/order-types` | Order types at checkout: dine-in (10% service charge) and takeout (packaging fee) |
| POST | `/api/checkout/quote` | What a served order will cost with an order type and pricing strategy (same body as `/api/checkout`), without paying. Waiter or manager only |
| GET | `/api/checkout/payment-options` | Whether card payments are on, with the Stripe publishable key the card field needs |
| POST | `/api/checkout` | Check out a served order with `{"orderId":"ORD-1001","orderType":"DINE_IN","pricingStrategy":"HAPPY_HOUR"}`, paid at the POS terminal; add `"paymentMethod":"CARD"` and `"cardPaymentMethodId":"pm_..."` to pay by card through Stripe. Returns the receipt and moves the order to PAID; 400 bad type, strategy or payment method, 404 unknown order, 409 not served yet. Waiter or manager only |

Kitchen commands are checked by role: sending needs a waiter or manager, cancelling a chef or manager (403 otherwise).

Example: sign in, then place an order (macOS / Linux shell; the cookie file keeps the session):

```bash
curl -c cookies.txt -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" -d '{"username":"waiter","password":"waiter123"}'

curl -b cookies.txt -X POST http://localhost:8080/api/orders \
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
| Adapter | `domain/payment`: `PosTerminalAdapter` wrapping `LegacyPosTerminal`, and `StripePaymentAdapter` wrapping Stripe's PaymentIntents API | 1 |
| Facade | `facade/RestaurantFacade` | 2 |
| State | `domain/order` (order lifecycle) | 2 |
| Singleton | `domain/kitchen` (`Kitchen`) | 2 |
| Template Method | `domain/checkout`: `CheckoutProcess` with `DineInCheckout` and `TakeoutCheckout` | 2 |

## Project structure

```
backend/src/main/java/com/group4bistro/
  BistroApplication.java   entry point (only class with main)
  api/                 REST controllers and response objects
  facade/              RestaurantFacade, the single entry point
  domain/              all design patterns, plain Java with no Spring
    menu/  order/  kitchen/  pricing/  payment/  checkout/  auth/
  persistence/         storage interfaces, in-memory versions for tests, jpa/ (the database)
  config/              sign-in and security rules, Stripe connection
  demo/                startup console demo
frontend/src/
  pages/        one file per screen
  components/   the ticket, the state stamp, option groups, the menu tree, order toasts
  styles/       design tokens, then base, component and page styles
  lib/  api/    formatting, the pattern lens, the shared live feed, toast rules, the API client
frontend/public/
  favicon.svg            the browser tab icon: an order ticket with an amber READY stamp
  favicon.ico            the same icon for browsers without SVG icons
  apple-touch-icon.png   the icon for a phone's home screen
```
