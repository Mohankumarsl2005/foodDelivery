package com.fooddelivery.payment.gateway;

import com.fooddelivery.payment.entity.PaymentMethod;

import java.math.BigDecimal;

/** Abstraction over a payment service provider. */
public interface PaymentGateway {

    /** Charges the given amount and returns the gateway decision. */
    PaymentResult process(BigDecimal amount, PaymentMethod method, String reference);

    record PaymentResult(
            boolean success,
            String transactionId,
            String message
    ) {
    }
}
