# Group 4 Bistro

A restaurant ordering system built to show the Gang of Four design patterns working together in a real full-stack app. Staff browse a menu of nested categories, build orders with add-ons, send them to the kitchen, and check out with the right price and payment method. Each of those jobs is solved by a design pattern, and every request passes through a single facade.

Built for CSYE 6300 Software Design Patterns at Northeastern University, Fall 2026.

![Java 21](https://img.shields.io/badge/Java-21-orange) ![Spring Boot 4.1](https://img.shields.io/badge/Spring%20Boot-4.1-6DB33F) ![React 19](https://img.shields.io/badge/React-19-61DAFB) ![Vite 8](https://img.shields.io/badge/Vite-8-646CFF)

## Team and patterns

Each member owns three patterns: two in Milestone 1 and one in Milestone 2.

| Member | Area | Milestone 1 | Milestone 2 |
|---|---|---|---|
| Sujay Sanakka Nagarajappa | Menu, project setup | Composite, Factory Method | Facade |
| Sakshi Deelip Sawant | Orders | Builder, Decorator | State |
| Ganesh Kishor Shetty | Kitchen | Command, Observer | Singleton |
| Thejashvi Venugopal | Pricing, payment, checkout | Strategy, Adapter | Template Method |

| Pattern | What it does here |
|---|---|
| Composite | The menu is a tree: categories hold sub-categories and dishes, and the whole menu renders, searches, and counts with one call |
| Factory Method | Each dish type has its own factory, so no code outside the factories calls `new` on a dish |
| Builder | Orders are assembled step by step and validated before they exist |
| Decorator | Add-ons like extra cheese or a combo wrap an order item, stacking price and description |
| Command | Kitchen requests are objects that can be queued, executed, and undone |
| Observer | The kitchen display and the waiter are notified when an order changes |
| Strategy | Regular, happy hour, and student pricing are swapped at runtime |
| Adapter | A legacy POS terminal with an awkward API sits behind a clean payment interface |
| Facade | `RestaurantFacade` is the one entry point the REST API and the demo use |
| State | Each order status is a class that decides which moves are allowed |
| Singleton | The whole app shares exactly one kitchen |
| Template Method | Dine-in and takeout checkout run the same fixed steps, differing only where they must |

## Architecture

```mermaid
flowchart LR
    ui["React + Vite"] -->|"REST /api"| api["Controllers"]
    api --> facade["RestaurantFacade"]
    facade --> domain["domain: all design patterns, plain Java"]
    facade --> repo["Repositories"]
    repo --> store[("In-memory now, H2 in Milestone 2")]
```

The patterns live in a plain-Java `domain` layer with no Spring code, so each one can be read and tested on its own. More detail in [`code/docs/architecture.md`](code/docs/architecture.md).

![UML class diagram: facade, menu, and order packages](code/docs/uml/class-diagram-1-facade-menu-order.png)

The second half of the class diagram (kitchen, pricing, payment, checkout) is in [`code/docs/uml/`](code/docs/uml/). Dashed boxes are Milestone 2 patterns.

## Status

| Milestone | Scope | Status |
|---|---|---|
| Milestone 1 (~40%) | Specification, design, 8 patterns, menu, order, kitchen, and pricing APIs | All 8 patterns merged; still open: send-to-kitchen and checkout by order id, pricing and payment tests |
| Milestone 2 (~80%) | Remaining 4 patterns, database, React pages, login, live kitchen updates | Planned |
| Final | Final code, slides, presentation | Planned |

## Quick start

You need JDK 21 or newer and Node.js 20.19+ (or 22.12+). Maven comes bundled through the wrapper.

```bash
# Terminal 1: backend on http://localhost:8080
cd code/backend
./mvnw spring-boot:run        # Windows: mvnw.cmd spring-boot:run

# Terminal 2: frontend on http://localhost:5173
cd code/frontend
npm install
npm run dev
```

On startup the backend prints a walkthrough of every pattern implemented so far. Full setup notes, the API list, and test commands are in [`code/README.md`](code/README.md).

## Repository layout

```
.
├── AGENTS.md            working rules for the team and for AI coding assistants
├── code/                everything that gets submitted
│   ├── backend/         Spring Boot API (com.group4bistro)
│   ├── frontend/        React + Vite app
│   └── docs/            architecture, UML, changelog
├── internal/            plan, shared contracts, document build scripts
├── milestones/          submitted documents (m1, m2, final)
├── presentation/        slides and demo script
└── reference/           our summary of the course requirements
```

## Working on the project

Read [`AGENTS.md`](AGENTS.md) first: it covers package ownership, code conventions, and the branch and pull request workflow. The task list for each person is in [`internal/implementation-plan.md`](internal/implementation-plan.md), and the shared interfaces and API shapes are in [`internal/contracts/`](internal/contracts/).
