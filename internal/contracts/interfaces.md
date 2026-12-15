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
    Optional<String> getNextStep();        // e.g. "start cooking"; empty when no plain advance is allowed
    Set<StaffRole> getAdvanceRoles();      // who may advance out of this status; empty when no plain advance is allowed
    void advance(Order order);
    void cancel(Order order);
    void pay(Order order);   // only a SERVED order allows it; checkout calls it
}
```

`Order`: constructor `Order(String id, int tableNumber, String customerName, List<OrderItem> items, String notes)`, getters for each field, and `getSubtotal()`. Sakshi's `OrderBuilder` calls this constructor. Milestone 2 (State) adds `getState()`, `advance()` and `cancel()` (both delegate to the current state and throw `IllegalStateException` for a move it forbids), `transitionTo(OrderState)` (used by the state classes) and `restoreState(OrderState)`, which puts back a saved state without the transition rules: for undoing a kitchen cancel (save `getState()` before `cancel()`, restore it in `undo()`) and for rebuilding stored orders. `OrderStates.fromName("PREPARING")` turns a stored status name back into its state. New orders start as `PlacedState`. `OrderBuilder.numberedBy(IntSupplier)` takes order numbers from another source than the builder's own counter (the facade's `newOrderBuilder()` passes the order repository's), `OrderBuilder.idFor(1004)` gives `"ORD-1004"`, and `OrderBuilder.numberOf("ORD-1004")` reads the number in an id. Ganesh and Thejashvi can create orders directly with the constructor for testing until the builder is in.

## Kitchen (Ganesh owns)

```java
public interface OrderCommand {
    void execute();
    void undo();
    String describe();
    Order getOrder();   // Milestone 2: the order it acts on, so the facade can save it
}

public interface OrderObserver {
    void update(Order order, OrderEvent event);
}

public enum OrderEvent { SENT_TO_KITCHEN, CANCELLED, SEND_UNDONE, CANCEL_UNDONE, STATUS_CHANGED, PAID }
```

`Kitchen` is a Singleton: everyone gets it through `Kitchen.getInstance()`; the constructor is private. `getSentAt(orderId)` returns when an order in the kitchen was sent (an undone cancel keeps the original time). Tests call `Kitchen.getInstance().reset()` in `@BeforeEach` to start with an empty kitchen. `restoreTicket(order, arrivedAt)` puts back a ticket kept from before a restart, with its original time; it is not a command, so nothing is announced and there is nothing to undo.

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

## Card payments through Stripe (Thejashvi owns, Adapter), final submission

```java
// The adaptee's interface: Stripe's PaymentIntents API, in Stripe's terms
public interface StripePaymentIntents {
    StripeIntent createAndConfirm(long amountInCents, String currency, String paymentMethodId,
                                  String orderId, String idempotencyKey);
}

public record StripeIntent(String id, String status, String errorType, String errorMessage) { }

// A second adapter for PaymentProcessor, one per card payment
public class StripePaymentAdapter implements PaymentProcessor {
    public StripePaymentAdapter(StripePaymentIntents stripe, String paymentMethodId);
}

public interface CardPayments {
    boolean isEnabled();
    PaymentProcessor forPaymentMethod(String paymentMethodId);
    static CardPayments disabled();
}
```

`StripeCardPayments` hands out a `StripePaymentAdapter` per card payment. In the app, `config/StripeConfig` builds it with `config/StripeRestClient` (HTTPS calls to Stripe) when `STRIPE_SECRET_KEY` holds a test key, and `CardPayments.disabled()` otherwise. The facade's two- and three-argument constructors use `CardPayments.disabled()`, so existing tests are unchanged; tests that need cards pass a `StripeCardPayments` around a stand-in `StripePaymentIntents`.

## Checkout (Thejashvi owns, Template Method, Milestone 2), implemented

```java
public abstract class CheckoutProcess {
    public CheckoutProcess(PaymentProcessor paymentProcessor);
    public final Receipt checkout(Order order, PricingStrategy pricing);   // the template method
    public final Quote quote(Order order, PricingStrategy pricing);        // the same steps up to, not including, payment
    public abstract String getOrderTypeName();                            // "Dine-in", "Takeout"
    public abstract String getChargeDescription();                        // "Service charge (10%)", "Packaging fee"
    public abstract double orderTypeCharge(double amountAfterPricing);
}

public record Receipt(String orderId, String orderType, double subtotal, String pricingStrategy,
                      double afterPricing, String chargeDescription, double orderTypeCharge,
                      double amountDue, PaymentResult payment, String status) { }

public record Quote(String orderId, String orderType, double subtotal, String pricingStrategy,
                    double afterPricing, String chargeDescription, double orderTypeCharge,
                    double amountDue) { }
```

`checkout(...)` always runs the same steps: refuse an order that is not `SERVED` (nothing is charged), subtotal, pricing strategy, order-type charge, pay through the `PaymentProcessor`, `order.advance()` to `PAID` if the payment was approved, receipt. `DineInCheckout` (10% service charge) and `TakeoutCheckout` (flat 1.00 packaging fee) fill in only the three abstract steps. It takes a `PaymentProcessor` in its constructor, so it uses the Adapter without knowing about the legacy terminal. The facade exposes it as `checkout(orderId, orderType, pricingStrategyKey)` returning `Optional<Receipt>` and saves the order afterwards.

## Sign-in roles (Thejashvi owns, Milestone 2), implemented

```java
public enum StaffRole { WAITER, CHEF, MANAGER }

public interface CurrentStaff {
    Optional<StaffRole> role();   // empty if nobody is signed in
}

// Decorator around a kitchen command: checks the role before execute() and undo()
public class AuthorizedCommand implements OrderCommand {
    public AuthorizedCommand(OrderCommand wrapped, CurrentStaff currentStaff, Set<StaffRole> allowedRoles);
    public boolean isAllowed();
    public void requireAllowed();   // throws NotAuthorizedException
}
```

These live in `domain/auth` with no Spring imports. `RestaurantFacade` wraps every `SendToKitchenCommand` (waiter, manager) and `CancelOrderCommand` (chef, manager) in an `AuthorizedCommand`, and checks the role before an undo so a refused undo leaves the kitchen history alone. In the app, `config/SecurityCurrentStaff` supplies the signed-in user's role. The two-argument facade constructor (used by tests) still exists and runs with manager rights; the Spring constructor takes a `CurrentStaff` as a third argument. When `Kitchen` becomes a Singleton, keep the wrapping in the facade.

## How the pieces connect

A waiter request reaches `RestaurantFacade.placeOrder(...)`, which looks up each `MenuItem`, wraps it as an `OrderItem` (plus decorators), and builds an `Order` (in the Placed state once State lands in Milestone 2). `sendToKitchen(orderId)` creates a `SendToKitchenCommand`, the single `Kitchen` executes it, and every attached `OrderObserver` gets `update(order, SENT_TO_KITCHEN)`. In Milestone 2, `advanceOrder(orderId)` moves the order through its states, and `checkout(orderId, orderType, strategy)` picks `DineInCheckout` or `TakeoutCheckout`. Checkout takes `order.getSubtotal()`, runs it through the chosen `PricingStrategy`, adds the order-type charge, and pays through the `PaymentProcessor` (the POS adapter).

`OrderRepository` (persistence): besides `save`, `findById` and `findAll`, it has `findHighestOrderNumber()` (0 when empty), `nextOrderNumber()` (the number for a new order, never handed out twice, even to several copies of the app sharing the storage; the database version uses a sequence), `saveSentAt(orderId, sentAt)` (null once the order has left the kitchen) and `findSentTimes()` (order id to sent time, earliest first). `RestaurantFacade.resumeFromStorage()` uses the sent times at startup to put kitchen tickets back.
