package com.fooddelivery.payment.gateway;

import com.fooddelivery.payment.entity.PaymentMethod;

import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * Deterministic mock gateway so the payment flow is demonstrable
 * without external PSP credentials. A real deployment replaces this
 * implementation (Stripe, Razorpay, ...) behind the same interface.
 */
@Component
public class MockPaymentGateway implements PaymentGateway {

    @Override
    public PaymentResult process(BigDecimal amount, PaymentMethod method, String reference) {
        if (method == PaymentMethod.CASH_ON_DELIVERY) {
            return new PaymentResult(false, null,
                    "Cash-on-delivery orders are settled by the courier and cannot be paid online");
        }

        return new PaymentResult(true, "MOCK-" + UUID.randomUUID(), "Approved");
    }
}
