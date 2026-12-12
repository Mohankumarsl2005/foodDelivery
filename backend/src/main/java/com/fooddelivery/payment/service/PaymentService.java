package com.fooddelivery.payment.service;

import com.fooddelivery.common.exception.BadRequestException;
import com.fooddelivery.common.exception.ConflictException;
import com.fooddelivery.common.exception.NotFoundException;
import com.fooddelivery.order.entity.Order;
import com.fooddelivery.order.entity.OrderStatus;
import com.fooddelivery.order.entity.OrderStatusTransitions;
import com.fooddelivery.order.repository.OrderRepository;
import com.fooddelivery.payment.entity.Payment;
import com.fooddelivery.payment.entity.PaymentMethod;
import com.fooddelivery.payment.entity.PaymentStatus;
import com.fooddelivery.payment.gateway.PaymentGateway;
import com.fooddelivery.payment.repository.PaymentRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final OrderRepository orderRepository;
    private final PaymentGateway paymentGateway;

    public PaymentService(PaymentRepository paymentRepository,
                          OrderRepository orderRepository,
                          PaymentGateway paymentGateway) {
        this.paymentRepository = paymentRepository;
        this.orderRepository = orderRepository;
        this.paymentGateway = paymentGateway;
    }

    @Transactional
    public Payment createPayment(Long orderId, PaymentMethod paymentMethod, String authenticatedEmail) {
        // The query checks both the order ID and its owner. A user cannot create
        // a payment for an order belonging to someone else.
        Order order = orderRepository.findByIdAndUser_Email(orderId, authenticatedEmail)
                .orElseThrow(() -> new NotFoundException("Order not found"));

        if (paymentRepository.findByOrder_Id(orderId).isPresent()) {
            throw new ConflictException("A payment already exists for this order");
        }

        if (paymentMethod == null) {
            throw new BadRequestException("Payment method is required");
        }

        BigDecimal amount = order.getTotalAmount();
        if (amount == null || amount.signum() <= 0) {
            throw new ConflictException("Order total must be greater than zero");
        }

        Payment payment = new Payment();
        payment.setOrder(order);
        payment.setAmount(amount);
        payment.setPaymentMethod(paymentMethod);
        payment.setStatus(PaymentStatus.PENDING);

        return paymentRepository.save(payment);
    }

    /**
     * Processes a pending payment through the gateway; on success the
     * order moves PLACED -> CONFIRMED via the documented state machine.
     */
    @Transactional
    public Payment confirmPayment(Long paymentId, String authenticatedEmail) {
        Payment payment = paymentRepository.findByIdAndOrder_User_Email(paymentId, authenticatedEmail)
                .orElseThrow(() -> new NotFoundException("Payment not found"));

        if (payment.getStatus() != PaymentStatus.PENDING) {
            throw new ConflictException("Only pending payments can be confirmed");
        }

        PaymentGateway.PaymentResult result = paymentGateway.process(
                payment.getAmount(),
                payment.getPaymentMethod(),
                "order-" + payment.getOrder().getId());

        payment.setTransactionId(result.transactionId());
        payment.setStatus(result.success() ? PaymentStatus.SUCCESS : PaymentStatus.FAILED);

        if (result.success() && payment.getOrder().getStatus() == OrderStatus.PLACED) {
            OrderStatusTransitions.validate(OrderStatus.PLACED, OrderStatus.CONFIRMED);
            Order order = payment.getOrder();
            order.setStatus(OrderStatus.CONFIRMED);
            orderRepository.save(order);
        }

        return paymentRepository.save(payment);
    }

    @Transactional(readOnly = true)
    public Payment getPaymentById(Long paymentId, String authenticatedEmail) {
        return paymentRepository.findByIdAndOrder_User_Email(paymentId, authenticatedEmail)
                .orElseThrow(() -> new NotFoundException("Payment not found"));
    }

    @Transactional(readOnly = true)
    public Payment getPaymentByOrderId(Long orderId, String authenticatedEmail) {
        return paymentRepository.findByOrder_IdAndOrder_User_Email(orderId, authenticatedEmail)
                .orElseThrow(() -> new NotFoundException("Payment not found"));
    }
}
