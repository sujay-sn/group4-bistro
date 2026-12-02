# Group 4 Bistro: Restaurant Ordering System

CSYE 6300 Software Design Patterns, Fall 2026, final project.

A restaurant ordering system built to show object-oriented design patterns working together: a menu that is a tree of categories and dishes, orders built step by step with add-ons, a kitchen queue, flexible pricing, and payments through a legacy POS terminal.

## Team (Group 4)

| Member | Area | Patterns |
|---|---|---|
| Sujay Sanakka Nagarajappa | Menu, project skeleton, facade | Composite, Factory Method, Facade |
| Sakshi Deelip Sawant | Orders | Builder, Decorator, State |
| Ganesh Kishor Shetty | Kitchen | Command, Observer, Singleton |
| Thejashvi Venugopal | Pricing, payment, checkout | Strategy, Adapter, Template Method |

## Tech stack

- Backend: Java 21, Spring Boot 4.1 (Spring Web MVC), Maven (wrapper included)
- Frontend: React 19, Vite 8
- Storage: in memory for Milestone 1; a database is planned for Milestone 2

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
| GET | `/api/menu` | Full menu as a| Pattern | Where | Milestone |
|---|---|---|
| Composite | `domain/menu`: `MenuComponent`, `MenuCategory`, `MenuItem` | 1 |
| Factory Method | `domain/menu`: `MenuItemFactory` and one factory per item type | 1 |
| Facade | `facade/RestaurantFacade` | 1 |
| Builder | `domain/order` | 1 |
| Decorator | `domain/order` (order add-ons) | 1 |
| State | `domain/order` (order lifecycle) | 1 |
| Command | `domain/kitchen` | 1 |
| Observer | `domain/kitchen` | 1 |
| Singleton | `domain/kitchen` (`Kitchen`) | 1 |
| Strategy | `domain/pricing` | 1 |
| Adapter | `domain/payment` | 1 |
| Template Method | `domain/checkout` (dine-in and takeout checkout) | 1 |
| State | lunch and dinner menus | 2 |
| Prototype | daily specials cloned from menu items | 2 |

 |
| Adapter | `domain/payment` | 1 |
| State | order lifecycle, lunch and dinner menus | 2 |
| Prototype | daily specials cloned from menu items | 2 |

## Project structure

```
backend/src/main/java/edu/neu/csye6300/
  Driver.java          entry point (only class with main)
  api/                 REST controllers and response objects
  facade/              RestaurantFacade, the single entry point
  domain/              all design patterns, plain Java with no Spring
    menu/  order/  kitchen/  pricing/  payment/  checkout/
  persistence/         storage interfaces and implementations
  demo/                startup console demo
frontend/src/
  pages/  components/  api/
docs/                  UML diagrams and changelog
```
