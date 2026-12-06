# Shared interfaces

These already exist in `code/backend/src/main/java/com/group4bistro/domain/` and compile. Code against them from day one. You may add methods; don't rename or remove existing ones without telling the team.

## Menu (Sujay), implemented

- `MenuComponent`: `getId()`, `getName()`, `getDescription()`, `isCategory()`, `render(indent)`, `findItem(id)` returning `Optional<MenuItem>`, `countItems()`, `add`, `remove`, `getChildren()`
- `MenuItem extends MenuComponent`: `getPrice()`, `isVegetarian()`, `getType()` (an `ItemType`), `getStation()`
- Get a dish anywhere in the app with `facade.findMenuItem("M203")`.

## Orders (Sakshi owns)

```java
public interface OrderItem {
    String getDescription();
    double getPrice();
}

// Milestone 2 (State pattern); the contract is already in place
public interface OrderState {
    String getName();
    void advance(Order order);
    void cancel(Order order);
}
```

`Order`: constructor `Order(String id, int tableNumber, String customerName, List<OrderItem> items, String notes)`, getters for each field, and `getSubtotal()`. Sakshi's `OrderBuilder` calls this constructor. Milestone 2 (State) adds `getState()`, `advance()` and `cancel()` (both delegate to the current state and throw `IllegalStateException` for a move it forbids), `transitionTo(OrderState)` (used by the state classes) and `restoreState(OrderState)`, which puts back a saved state without the transition rules: for undoing a kitchen cancel (save `getState()` before `cancel()`, restore it in `undo()`) and for rebuilding stored orders. `OrderStates.fromName("PREPARING")` turns a stored status name back into its state. New orders start as `PlacedState`. Ganesh and Thejashvi can create orders directly with the constructor for testing until the builder is in.

## Kitchen (Ganesh owns)

```java
public interface OrderCommand {
    void execute();
    void undo();
    String describe();
}

public interface OrderObserver {
    void update(Order order, OrderEvent event);
}

public enum OrderEvent { SENT_TO_KITCHEN, CANCELLED, SEND_UNDONE, CANCEL_UNDONE }
```

In Milestone 2 `Kitchen` becomes a Singleton: everyone gets it through `Kitchen.getInstance()`, never `new`. Until then, only `RestaurantFacade` creates it.

## Pricing (Thejashvi owns)

```java
public interface PricingStrategy {
    String getName();
    double apply(double subtotal);
}
```

## Payment (Thejashvi owns)

```java
public interface PaymentProcessor {
    PaymentResult pay(String orderId, double amount);
}

public record PaymentResult(boolean success, String transactionId, String message) { }
```

## Checkout (Thejashvi owns, Template Method, Milestone 2)

`CheckoutProcess` (abstract) has one `public final` method, `checkout(Order order, PricingStrategy pricing)`, that always runs the same steps in the same order and returns a receipt. `DineInCheckout` and `TakeoutCheckout` fill in only the steps that differ, such as the order-type charge and the receipt heading. It takes a `PaymentProcessor` in its constructor, so it uses the Adapter without knowing about the legacy terminal.

## How the pieces connect

A waiter request reaches `RestaurantFacade.placeOrder(...)`, which looks up each `MenuItem`, wraps it as an `OrderItem` (plus decorators), and builds an `Order` (in the Placed state once State lands in Milestone 2). `sendToKitchen(orderId)` creates a `SendToKitchenCommand`, the single `Kitchen` executes it, and every attached `OrderObserver` gets `update(order, SENT_TO_KITCHEN)`. In Milestone 2, `advanceOrder(orderId)` moves the order through its states, and `checkout(orderId, orderType, strategy)` picks `DineInCheckout` or `TakeoutCheckout`. Checkout takes `order.getSubtotal()`, runs it through the chosen `PricingStrategy`, adds the order-type charge, and pays through the `PaymentProcessor` (the POS adapter).
