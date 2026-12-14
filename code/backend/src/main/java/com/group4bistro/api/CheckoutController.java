package com.group4bistro.api;

import com.group4bistro.config.StripeConfig;
import com.group4bistro.facade.RestaurantFacade;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Checkout endpoints. Thin by design: translate HTTP to facade calls and back.
 */
@RestController
@RequestMapping("/api/checkout")
public class CheckoutController {

    private final RestaurantFacade facade;
    private final String publishableKey;

    public CheckoutController(RestaurantFacade facade,
            @Value("${bistro.stripe.publishable-key:}") String publishableKey) {
        this.facade = facade;
        this.publishableKey = publishableKey == null ? "" : publishableKey.trim();
    }

    /**
     * POST /api/checkout prices, charges and closes a served order, at the POS
     * terminal or by card through Stripe. Returns the receipt (a declined payment
     * is still a receipt, with the order left SERVED), 400 for a missing id, an
     * unknown order type, pricing strategy or payment method, or a card payment
     * the server cannot take, 404 for an unknown order, or 409 if the order has
     * not been served yet or is already paid.
     */
    @PostMapping
    public ResponseEntity<?> checkout(@RequestBody CheckoutRequest request) {
        try {
            return facade.checkout(request.orderId(), request.orderType(), request.pricingStrategy(),
                            request.paymentMethod(), request.cardPaymentMethodId())
                    .<ResponseEntity<?>>map(receipt -> ResponseEntity.ok(CheckoutMapper.toResponse(receipt)))
                    .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND)
                            .body(new ErrorResponse("No order with id " + request.orderId())));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(new ErrorResponse(e.getMessage()));
        } catch (IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(new ErrorResponse(e.getMessage()));
        }
    }

    /**
     * POST /api/checkout/quote works out what a served order will cost with the
     * chosen order type and pricing strategy, without paying or changing the
     * order. Same request body and error responses as POST /api/checkout.
     */
    @PostMapping("/quote")
    public ResponseEntity<?> quote(@RequestBody CheckoutRequest request) {
        try {
            return facade.quote(request.orderId(), request.orderType(), request.pricingStrategy())
                    .<ResponseEntity<?>>map(quote -> ResponseEntity.ok(CheckoutMapper.toResponse(quote)))
                    .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND)
                            .body(new ErrorResponse("No order with id " + request.orderId())));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(new ErrorResponse(e.getMessage()));
        } catch (IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(new ErrorResponse(e.getMessage()));
        }
    }

    /** GET /api/checkout/order-types lists the order types a waiter can pick at checkout. */
    @GetMapping("/order-types")
    public List<OrderTypeResponse> getOrderTypes() {
        return CheckoutMapper.toOrderTypeResponses(facade.getCheckoutProcesses());
    }

    /**
     * GET /api/checkout/payment-options says whether checkout can take cards. Cards
     * are on only when both Stripe test keys are set on the server.
     */
    @GetMapping("/payment-options")
    public PaymentOptionsResponse getPaymentOptions() {
        boolean cardEnabled = facade.isCardPaymentEnabled() && StripeConfig.isTestPublishableKey(publishableKey);
        return new PaymentOptionsResponse(cardEnabled, cardEnabled ? publishableKey : null);
    }
}
