package com.group4bistro.api;

import com.group4bistro.domain.checkout.CheckoutProcess;
import com.group4bistro.domain.checkout.Quote;
import com.group4bistro.domain.checkout.Receipt;
import com.group4bistro.domain.payment.PaymentResult;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Converts checkout results to API shapes, so the domain classes never need
 * JSON annotations.
 */
public class CheckoutMapper {

    private CheckoutMapper() {
    }

    public static ReceiptResponse toResponse(Receipt receipt) {
        PaymentResult payment = receipt.payment();
        return new ReceiptResponse(receipt.orderId(), receipt.orderType(), receipt.subtotal(),
                receipt.pricingStrategy(), receipt.afterPricing(), receipt.chargeDescription(),
                receipt.orderTypeCharge(), receipt.amountDue(), receipt.status(),
                new ReceiptResponse.PaymentResponse(payment.success(), payment.transactionId(), payment.message()));
    }

    public static QuoteResponse toResponse(Quote quote) {
        return new QuoteResponse(quote.orderId(), quote.orderType(), quote.subtotal(), quote.pricingStrategy(),
                quote.afterPricing(), quote.chargeDescription(), quote.orderTypeCharge(), quote.amountDue());
    }

    public static List<OrderTypeResponse> toOrderTypeResponses(Map<String, CheckoutProcess> processes) {
        List<OrderTypeResponse> responses = new ArrayList<>();
        for (Map.Entry<String, CheckoutProcess> entry : processes.entrySet()) {
            CheckoutProcess process = entry.getValue();
            responses.add(new OrderTypeResponse(entry.getKey(), process.getOrderTypeName(),
                    process.getChargeDescription()));
        }
        return responses;
    }
}
