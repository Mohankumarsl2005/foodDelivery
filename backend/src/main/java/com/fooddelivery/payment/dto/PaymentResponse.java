package com.fooddelivery.payment.dto;

import com.fooddelivery.payment.entity.Payment;
import com.fooddelivery.payment.entity.PaymentMethod;
import com.fooddelivery.payment.entity.PaymentStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Stable API representation of a payment. Avoids serializing the JPA Order
 * relationship and its associated customer data.
 */
public record PaymentResponse(
        Long id,
        Long orderId,
        BigDecimal amount,
        PaymentMethod paymentMethod,
        PaymentStatus status,
        String transactionId,
        LocalDateTime createdAt) {

    public static PaymentResponse from(Payment payment) {
        return new PaymentResponse(
                payment.getId(),
                payment.getOrder().getId(),
                payment.getAmount(),
                payment.getPaymentMethod(),
                payment.getStatus(),
                payment.getTransactionId(),
                payment.getCreatedAt());
    }
}
