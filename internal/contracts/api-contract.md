# API contract

All endpoints are under `/api`. JSON in and out. Errors return a plain status code for now (400 for bad input, 404 for unknown ids). Change this file before changing an endpoint, and tell the team.

## Menu (Sujay), done

`GET /api/menu` returns the menu tree. Categories have `kind: "CATEGORY"`, `itemCount`, and `children`; items have `kind: "ITEM"` and `price`. Fields that don't apply are `null`.

```json
{
  "id": "MENU", "kind": "CATEGORY", "name": "Group 4 Bistro", "itemCount": 13,
  "children": [
    {
      "id": "C-STARTERS", "kind": "CATEGORY", "name": "Starters", "itemCount": 3,
      "children": [
        { "id": "S101", "kind": "ITEM", "name": "Garlic Bread", "price": 6.5,
          "itemType": "Starter", "station": "Prep station", "vegetarian": true }
      ]
    }
  ]
}
```

`GET /api/menu/items/{itemId}` returns one item node, or 404.

## Orders (Sakshi), Milestone 1

`POST /api/orders`

```json
{
  "tableNumber": 5,
  "customerName": "Alex",
  "notes": "No onions",
  "items": [
    { "menuItemId": "M203", "addOns": ["EXTRA_CHEESE", "MAKE_IT_COMBO"] },
    { "menuItemId": "B401", "addOns": [] }
  ]
}
```

Add-on codes: `EXTRA_CHEESE`, `MAKE_IT_COMBO`, `EXTRA_SPICY`. Sakshi sets the prices. Unknown menu item or add-on code returns 400.

Response `201 Created`:

```json
{
  "orderId": "ORD-1001",
  "tableNumber": 5,
  "customerName": "Alex",
  "notes": "No onions",
  "items": [
    { "description": "Classic Cheeseburger + Extra Cheese + Combo", "price": 21.25 },
    { "description": "Fresh Lemonade", "price": 4.5 }
  ],
  "subtotal": 25.75
}
```

`GET /api/orders/add-ons` lists the add-ons for the waiter screen: `[ { "code": "EXTRA_CHEESE", "label": "Extra Cheese", "price": 1.5 }, { "code": "MAKE_IT_COMBO", "label": "Combo", "price": 4.5 }, { "code": "EXTRA_SPICY", "label": "Extra Spicy", "price": 0.75 } ]`.

`GET /api/orders/{orderId}` returns the same shape, or 404. In Milestone 2 both responses also carry `"status": "PLACED"` and so on.

Milestone 2 (State): `POST /api/orders/{orderId}/advance` moves the order to its next state (PLACED, PREPARING, READY, SERVED, PAID) and returns the same shape, now with `"status"`. PLACED to PREPARING means the kitchen accepted the order, so it needs the order to have been sent to the kitchen first. An invalid move returns 409 with an error message, e.g. `{ "error": "Cannot advance an order that is already PAID" }` or `{ "error": "Cannot accept order ORD-1004 before it has been sent to the kitchen" }`; an unknown id returns 404. Cancelling is allowed in PLACED, PREPARING and READY and refused once SERVED. `CANCELLED` is reached only through the kitchen cancel command (being wired to the order state with the kitchen).

## Kitchen (Ganesh)

- `POST /api/kitchen/orders/{orderId}/send` queues a `SendToKitchenCommand` and runs it. Returns the queue; 404 if no order with that id was placed, 409 if it is already in the kitchen.
- `POST /api/kitchen/orders/{orderId}/cancel` runs a `CancelOrderCommand`. Returns the queue; 404 if the order isn't in the kitchen.
- `POST /api/kitchen/undo` undoes the last command. Returns the queue.
- `GET /api/kitchen/queue` returns `{ "orders": [ { "orderId": "ORD-1001", "tableNumber": 5, "items": ["..."] } ] }`.
- Milestone 2: `GET /api/kitchen/stream` (Server-Sent Events) pushes each `OrderEvent` live.

## Pricing, payment and checkout (Thejashvi), optional in Milestone 1

- `GET /api/pricing/strategies` returns `[ { "key": "REGULAR", "name": "Regular price" }, { "key": "HAPPY_HOUR", "name": "Happy hour (20% off)" }, ... ]`.
- `POST /api/checkout` with `{ "orderId": "ORD-1001", "orderType": "TAKEOUT", "pricingStrategy": "HAPPY_HOUR" }` returns the receipt below. In Milestone 1 `orderType` is optional and ignored; in Milestone 2 it is `DINE_IN` or `TAKEOUT` and picks the Template Method subclass; the charge amounts are Thejashvi's call (the 1.00 packaging fee is only an example).

```json
{
  "orderId": "ORD-1001",
  "subtotal": 25.75,
  "pricingStrategy": "Happy hour (20% off)",
  "afterPricing": 20.6,
  "orderType": "Takeout",
  "orderTypeCharge": 1.0,
  "amountDue": 21.6,
  "payment": { "success": true, "transactionId": "POS-48213", "message": "Approved" }
}
```
