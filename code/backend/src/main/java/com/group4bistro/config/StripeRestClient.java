package com.group4bistro.config;

import java.net.http.HttpClient;
import java.time.Duration;
import java.util.Map;

import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import com.group4bistro.domain.payment.StripeIntent;
import com.group4bistro.domain.payment.StripePaymentIntents;

/**
 * Calls Stripe's PaymentIntents API over HTTPS
 * (POST https://api.stripe.com/v1/payment_intents) with the secret key.
 * The key stays on the server and is only ever read from the environment.
 */
public class StripeRestClient implements StripePaymentIntents {

    private static final String STRIPE_API = "https://api.stripe.com/v1";
    private static final ParameterizedTypeReference<Map<String, Object>> JSON_OBJECT =
            new ParameterizedTypeReference<>() {
            };

    private final RestClient restClient;

    public StripeRestClient(String secretKey) {
        if (secretKey == null || secretKey.isBlank()) {
            throw new IllegalArgumentException("A Stripe secret key is required");
        }
        HttpClient http = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10)).build();
        JdkClientHttpRequestFactory requestFactory = new JdkClientHttpRequestFactory(http);
        requestFactory.setReadTimeout(Duration.ofSeconds(30));
        this.restClient = RestClient.builder()
                .baseUrl(STRIPE_API)
                .requestFactory(requestFactory)
                .defaultHeader(HttpHeaders.AUTHORIZATION, "Bearer " + secretKey.trim())
                .build();
    }

    @Override
    public StripeIntent createAndConfirm(long amountInCents, String currency, String paymentMethodId,
            String orderId, String idempotencyKey) {
        MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
        form.add("amount", Long.toString(amountInCents));
        form.add("currency", currency);
        form.add("payment_method", paymentMethodId);
        // Stripe picks the payment methods (payment_method_types is no longer accepted). Redirects are
        // off because the server confirms the card in this one request, with no page to return to.
        form.add("automatic_payment_methods[enabled]", "true");
        form.add("automatic_payment_methods[allow_redirects]", "never");
        form.add("confirm", "true");
        form.add("description", "Group 4 Bistro order " + orderId);
        form.add("metadata[order_id]", orderId);
        try {
            Map<String, Object> body = restClient.post()
                    .uri("/payment_intents")
                    .header("Idempotency-Key", idempotencyKey)
                    .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                    .body(form)
                    .exchange((request, response) -> response.bodyTo(JSON_OBJECT));
            return toIntent(body);
        } catch (RestClientException e) {
            return new StripeIntent(null, null, "api_connection_error", "Could not reach Stripe");
        }
    }

    /**
     * Reads Stripe's JSON answer: a PaymentIntent ({ "id", "status", ... }) on
     * success, or { "error": { "type", "message", "payment_intent" } } on failure.
     */
    public static StripeIntent toIntent(Map<String, Object> body) {
        if (body == null) {
            return new StripeIntent(null, null, "api_error", "Stripe sent an empty answer");
        }
        if (body.get("error") instanceof Map<?, ?> error) {
            String intentId = error.get("payment_intent") instanceof Map<?, ?> intent ? text(intent.get("id")) : null;
            String message = text(error.get("message"));
            return new StripeIntent(intentId, null, text(error.get("type")),
                    message == null ? "Stripe refused the payment" : message);
        }
        return new StripeIntent(text(body.get("id")), text(body.get("status")), null, null);
    }

    private static String text(Object value) {
        return value == null ? null : value.toString();
    }
}
