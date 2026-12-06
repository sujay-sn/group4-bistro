# Architecture

Group 4 Bistro is a React single-page app talking to a Spring Boot REST API. Every request goes through one class, `RestaurantFacade`, and all design patterns live in a plain-Java `domain` layer that has no Spring code in it. Spring and React are a thin shell around that layer, so each pattern can be read, tested, and demoed on its own.

## Layers

```mermaid
flowchart TB
    subgraph browser["Browser: React + Vite (code/frontend)"]
        menu_page["Menu page"]
        other_pages["Waiter, Kitchen, Checkout, Login pages (Milestone 2)"]
    end

    subgraph backend["Spring Boot (code/backend)"]
        api["api: REST controllers and response objects"]
        facade["facade: RestaurantFacade"]
        subgraph domain["domain: plain Java, every design pattern"]
            d_menu["menu: Composite, Factory Method"]
            d_order["order: Builder, Decorator, State (M2)"]
            d_kitchen["kitchen: Command, Observer, Singleton (M2)"]
            d_pay["pricing and payment: Strategy, Adapter"]
            d_checkout["checkout: Template Method (M2)"]
        end
        persistence["persistence: repository interfaces"]
    end

    store[("H2 via Spring Data JPA (dev profile, in memory)")]

    menu_page -- "REST /api" --> api
    other_pages -.->|"REST + Server-Sent Events (M2)"| api
    api --> facade
    facade --> d_menu & d_order & d_kitchen & d_pay & d_checkout
    facade --> persistence
    persistence --> store
```

During development the Vite dev server proxies `/api` to `localhost:8080`, so the frontend needs no CORS setup.

## How a request flows

Placing an order and sending it to the kitchen, the main Milestone 1 flow. The send endpoint is still being wired up, so for now the startup demo calls `sendToKitchen(order)` on the facade directly:

```mermaid
sequenceDiagram
    participant UI as React (Waiter page)
    participant C as OrderController / KitchenController
    participant F as RestaurantFacade
    participant R as Repositories
    participant D as domain (order, kitchen)

    UI->>C: POST /api/orders {tableNumber, items, addOns}
    C->>F: placeOrder(...)
    F->>R: findItemById("M203")
    R-->>F: MenuItem
    F->>D: OrderBuilder + add-on decorators
    D-->>F: Order
    F->>R: save(order)
    F-->>C: Order
    C-->>UI: 201 Created {orderId, items, subtotal}

    UI->>C: POST /api/kitchen/orders/{orderId}/send (planned)
    C->>F: sendToKitchen(orderId) (planned: findOrder, then sendToKitchen(order))
    F->>D: Kitchen.execute(SendToKitchenCommand)
    D->>D: command.execute(), kitchen.notifyObservers(...)
    Note over D: KitchenDisplay and WaiterNotifier get update(order, SENT_TO_KITCHEN)
    F-->>C: kitchen queue
    C-->>UI: 200 OK
```

## Packages

| Package (`com.group4bistro`) | Responsibility | Spring allowed? |
|---|---|---|
| `BistroApplication` | Entry point, the only `main` | Yes |
| `api` | Controllers: translate HTTP to facade calls and back; response objects and mappers | Yes |
| `facade` | `RestaurantFacade`, the single entry point into the system | Yes (`@Service`) |
| `domain/*` | Every design pattern, in plain Java | **No** |
| `persistence` | Repository interfaces, in-memory versions for unit tests, and `persistence/jpa` (entities, mappers, database repositories) | Yes |
| `demo` | Startup console walkthrough of each pattern (`PatternDemo` per area) | Yes |
| `config` (Milestone 2) | Security, Server-Sent Events | Yes |

## Rules that keep the design readable

- No Spring imports in `domain/`. If a pattern class needs something from Spring, the facade passes it in.
- Controllers never reach into `domain/` directly; they call the facade.
- Storage always sits behind an interface, so switching from in-memory storage to the database touched only `persistence/`, and moving to another database later only changes configuration.
- The database runs under the `dev` profile (H2 in memory, reseeded on every start), which is the default, so the app runs with no setup.
- Pattern classes never carry JPA annotations. Milestone 2 adds separate entity classes plus mappers.

The full class-level design is in [`uml/`](uml/): the [class diagram PDF](uml/class-diagram.pdf), plus PNGs of each half. Dashed boxes there are Milestone 2 patterns.
