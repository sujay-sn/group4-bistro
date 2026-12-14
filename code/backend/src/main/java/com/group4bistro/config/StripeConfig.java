package com.group4bistro.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.group4bistro.domain.payment.CardPayments;
import com.group4bistro.domain.payment.StripeCardPayments;

/**
 * Turns card payments through Stripe on when a Stripe test-mode secret key is
 * set in the STRIPE_SECRET_KEY environment variable. Without one, the app runs
 * exactly as before and checkout pays at the POS terminal only. Live keys are
 * refused, so this project can never charge a real card.
 */
@Configuration
public class StripeConfig {

    private static final Logger LOG = LoggerFactory.getLogger(StripeConfig.class);

    @Bean
    public CardPayments cardPayments(@Value("${bistro.stripe.secret-key:}") String secretKey) {
        return cardPaymentsFor(secretKey);
    }

    /** Card payments for the given secret key: on for a test key, off otherwise. */
    public static CardPayments cardPaymentsFor(String secretKey) {
        if (secretKey == null || secretKey.isBlank()) {
            LOG.info("Card payments are off: set STRIPE_SECRET_KEY to a Stripe test key to turn them on.");
            return CardPayments.disabled();
        }
        String key = secretKey.trim();
        if (!isTestSecretKey(key)) {
            LOG.warn("Card payments are off: STRIPE_SECRET_KEY is not a Stripe test-mode key (sk_test_...).");
            return CardPayments.disabled();
        }
        LOG.info("Card payments are on, through Stripe in test mode.");
        return new StripeCardPayments(new StripeRestClient(key));
    }

    /** True for a Stripe test-mode secret or restricted key. */
    public static boolean isTestSecretKey(String key) {
        return key != null && (key.startsWith("sk_test_") || key.startsWith("rk_test_"));
    }

    /** True for a Stripe test-mode publishable key, the one the browser uses. */
    public static boolean isTestPublishableKey(String key) {
        return key != null && key.startsWith("pk_test_");
    }
}
