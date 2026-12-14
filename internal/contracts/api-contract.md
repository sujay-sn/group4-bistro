# API contract

All endpoints are under `/api`. JSON in and out. Errors return a plain status code for now (400 for bad input, 404 for unknown ids). Change this file before changing an endpoint, and tell the team.

## Sign-in (Thejashvi), Milestone 2

Session login with Spring Security: a successful login sets a session cookie that signs every later request (same origin through the Vite proxy, so `fetch` sends it automatically). `GET /api/menu/**` and `/api/auth/**` are open to everyone; every other `/api` call needs a signed-in user (401 otherwise), and `/api/checkout/**` needs `WAITER` or `MANAGER` (403 otherwise).

- `POST /api/auth/login` with `{ "username": "waiter", "password": "waiter123" }` returns `{ "username": "waiter", "role": "WAITER" }`, or 401 with `{ "error": "Wrong username or password" }`.
- `POST /api/auth/logout` ends the session; 204.
- `GET /api/auth/me` returns the signed-in staff member, or 401.

Demo accounts (in memory): `waiter` / `waiter123`, `chef` / `chef123`, `manager` / `manager123`. Roles and kitchen commands: sending an order to the kitchen needs `WAITER` or `MANAGER`; cancelling needs `CHEF` or `MANAGER`; undo needs whichever roles may run the command being undone. A refused kitchen command returns 403 with `{ "error": "WAITER is not allowed to: Cancel order ORD-1001" }`.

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

`GET /api/orders` returns every order still in progress (not PAID or CANCELLED), oldest first, as a list of the same shape. The waiter page loads it whenever it opens and again on every kitchen stream event.

`GET /api/orders/{orderId}` returns the same shape, or 404. In Milestone 2 both responses also carry `"status": "PLACED"` and so on.

Milestone 2 (State): `POST /api/orders/{orderId}/advance` moves the order to its next state (PLACED, PREPARING, READY, SERVED) and returns the same shape, now with `"status"`. PAID is reached only through `POST /api/checkout`; advancing a SERVED order returns 409 (`{ "error": "A SERVED order becomes PAID only through checkout" }`). PLACED to PREPARING means the kitchen accepted the order, so it needs the order to have been sent to the kitchen first. An invalid move returns 409 with an error message, e.g. `{ "error": "Cannot advance an order that is already PAID" }` or `{ "error": "Cannot accept order ORD-1004 before it has been sent to the kitchen" }`; an unknown id returns 404. Cancelling is allowed in PLACED, PREPARING and READY and refused once SERVED. `CANCELLED` is reached only through the kitchen cancel command.

## Kitchen (Ganesh)

- `POST /api/kitchen/orders/{orderId}/send` queues a `SendToKitchenCommand` and runs it. Returns the queue; 404 if no order with that id was placed, 409 if it is already in the kitchen.
- `POST /api/kitchen/orders/{orderId}/cancel` runs a `CancelOrderCommand`. Returns the queue; 404 if the order isn't in the kitchen.
- `POST /api/kitchen/undo` undoes the last command. Returns the queue.
- `GET /api/kitchen/queue` returns `{ "orders": [ { "orderId": "ORD-1001", "tableNumber": 5, "items": ["..."] } ] }`.
- `GET /api/kitchen/stream` (Server-Sent Events, signed in) keeps the connection open and sends a `kitchen` event for every change: `{ "event": "SENT_TO_KITCHEN", "orderId": "ORD-1001", "tableNumber": 5, "status": "PLACED", "orders": [ ...the whole queue after the change... ] }`. `event` is an `OrderEvent` name (`PAID` arrives after a successful checkout, for an order that has already left the queue), or `CONNECTED` for the first message, which has only `orders`.

## Pricing, payment and checkout (Thejashvi)

- `GET /api/pricing/strategies` returns `[ { "key": "REGULAR", "name": "Regular price" }, { "key": "HAPPY_HOUR", "name": "Happy hour (20% off)" }, { "key": "STUDENT", "name": "Student discount (10% off)" } ]`.
- `GET /api/checkout/order-types` returns `[ { "key": "DINE_IN", "name": "Dine-in", "chargeDescription": "Service charge (10%)" }, { "key": "TAKEOUT", "name": "Takeout", "chargeDescription": "Packaging fee" } ]`.
- `GET /api/checkout/payment-options` returns `{ "cardEnabled": true, "publishableKey": "pk_test_..." }`, or `{ "cardEnabled": false, "publishableKey": null }` when the server has no Stripe test keys (`STRIPE_SECRET_KEY`, `STRIPE_PUBLISHABLE_KEY`). The publishable key is public by design; the secret key never leaves the server.
- `POST /api/checkout` with `{ "orderId": "ORD-1001", "orderType": "TAKEOUT", "pricingStrategy": "HAPPY_HOUR" }` pays at the POS terminal. To pay by card, add `"paymentMethod": "CARD"` and `"cardPaymentMethodId": "pm_..."`, the id Stripe.js creates in the browser from the card field (the card number never reaches our server); the server charges it through Stripe in test mode and the receipt's `transactionId` is the Stripe PaymentIntent id (`pi_...`). `paymentMethod` is `POS` (default) or `CARD`. `orderType` (`DINE_IN` or `TAKEOUT`) picks the Template Method subclass and `pricingStrategy` the Strategy; both keys ignore case. Dine-in adds a 10% service charge on the amount after pricing; takeout adds a flat 1.00 packaging fee. The order must be `SERVED`: an approved payment moves it to `PAID`, a declined one leaves it `SERVED` (still a 200 with `payment.success: false`). Errors carry `{ "error": "..." }`: 400 for a missing `orderId`, an unknown order type, pricing strategy or payment method, or `CARD` when card payments are off or no card was sent, 404 for an unknown order, 409 if the order is not served yet or is already paid. A declined card is a 200 receipt with `payment.success: false` and Stripe's reason, e.g. `"Declined: Your card was declined"`.

```json
{
  "orderId": "ORD-1001",
  "orderType": "Takeout",
  "subtotal": 25.75,
  "pricingStrategy": "Happy hour (20% off)",
  "afterPricing": 20.6,
  "chargeDescription": "Packaging fee",
  "orderTypeCharge": 1.0,
  "amountDue": 21.6,
  "status": "PAID",
  "payment": { "success": true, "transactionId": "POS-48213", "message": "Approved" }
}
```
