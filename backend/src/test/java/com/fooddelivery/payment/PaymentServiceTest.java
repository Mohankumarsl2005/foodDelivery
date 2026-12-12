package com.fooddelivery.payment;

import com.fooddelivery.common.exception.ConflictException;
import com.fooddelivery.common.exception.NotFoundException;
import com.fooddelivery.order.entity.Order;
import com.fooddelivery.order.entity.OrderStatus;
import com.fooddelivery.order.repository.OrderRepository;
import com.fooddelivery.payment.entity.Payment;
import com.fooddelivery.payment.entity.PaymentMethod;
import com.fooddelivery.payment.entity.PaymentStatus;
import com.fooddelivery.payment.gateway.MockPaymentGateway;
import com.fooddelivery.payment.gateway.PaymentGateway;
import com.fooddelivery.payment.repository.PaymentRepository;
import com.fooddelivery.payment.service.PaymentService;
import com.fooddelivery.user.entity.User;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PaymentServiceTest {

    @Mock
    private PaymentRepository paymentRepository;

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private PaymentGateway paymentGateway;

    @InjectMocks
    private PaymentService paymentService;

    private Order order(long id, String email, BigDecimal total) {
        User customer = new User();
        customer.setId(7L);
        customer.setEmail(email);
        customer.setRole(User.Role.CUSTOMER);

        Order order = new Order();
        order.setId(id);
        order.setUser(customer);
        order.setTotalAmount(total);
        order.setStatus(OrderStatus.PLACED);
        return order;
    }

    @Test
    void createPayment_shouldSnapshotOrderTotalAsPending() {
        Order o = order(500L, "customer@example.com", new BigDecimal("200.00"));
        when(orderRepository.findByIdAndUser_Email(500L, "customer@example.com"))
                .thenReturn(Optional.of(o));
        when(paymentRepository.findByOrder_Id(500L)).thenReturn(Optional.empty());
        when(paymentRepository.save(any(Payment.class))).thenAnswer(inv -> {
            Payment p = inv.getArgument(0);
            p.setId(1L);
            return p;
        });

        Payment payment = paymentService.createPayment(
                500L, PaymentMethod.UPI, "customer@example.com");

        assertEquals(PaymentStatus.PENDING, payment.getStatus());
        assertEquals(new BigDecimal("200.00"), payment.getAmount());
        assertEquals(o, payment.getOrder());
    }

    @Test
    void createPayment_shouldRejectDuplicateAndForeignOrders() {
        Order o = order(500L, "customer@example.com", new BigDecimal("200.00"));

        when(orderRepository.findByIdAndUser_Email(500L, "other@example.com"))
                .thenReturn(Optional.empty());
        assertThrows(NotFoundException.class, () -> paymentService.createPayment(
                500L, PaymentMethod.UPI, "other@example.com"));

        when(orderRepository.findByIdAndUser_Email(500L, "customer@example.com"))
                .thenReturn(Optional.of(o));
        when(paymentRepository.findByOrder_Id(500L)).thenReturn(Optional.of(new Payment()));
        assertThrows(ConflictException.class, () -> paymentService.createPayment(
                500L, PaymentMethod.UPI, "customer@example.com"));
    }

    @Test
    void confirmPayment_shouldSucceedAndConfirmOrder() {
        Order o = order(500L, "customer@example.com", new BigDecimal("200.00"));

        Payment payment = new Payment();
        payment.setId(1L);
        payment.setOrder(o);
        payment.setAmount(new BigDecimal("200.00"));
        payment.setPaymentMethod(PaymentMethod.UPI);
        payment.setStatus(PaymentStatus.PENDING);

        when(paymentRepository.findByIdAndOrder_User_Email(1L, "customer@example.com"))
                .thenReturn(Optional.of(payment));
        when(paymentGateway.process(any(), any(), any()))
                .thenReturn(new PaymentGateway.PaymentResult(true, "TXN-1", "Approved"));
        when(paymentRepository.save(any(Payment.class))).thenAnswer(inv -> inv.getArgument(0));

        Payment confirmed = paymentService.confirmPayment(1L, "customer@example.com");

        assertEquals(PaymentStatus.SUCCESS, confirmed.getStatus());
        assertEquals("TXN-1", confirmed.getTransactionId());
        assertEquals(OrderStatus.CONFIRMED, o.getStatus());
    }

    @Test
    void confirmPayment_shouldRejectNonPending() {
        Order o = order(500L, "customer@example.com", new BigDecimal("200.00"));

        Payment payment = new Payment();
        payment.setId(1L);
        payment.setOrder(o);
        payment.setStatus(PaymentStatus.SUCCESS);

        when(paymentRepository.findByIdAndOrder_User_Email(1L, "customer@example.com"))
                .thenReturn(Optional.of(payment));

        assertThrows(ConflictException.class,
                () -> paymentService.confirmPayment(1L, "customer@example.com"));
    }

    @Test
    void mockGateway_shouldDeclineCashOnDelivery() {
        assertFalse(new MockPaymentGateway()
                .process(new BigDecimal("200.00"), PaymentMethod.CASH_ON_DELIVERY, "order-500")
                .success());
        assertTrue(new MockPaymentGateway()
                .process(new BigDecimal("200.00"), PaymentMethod.UPI, "order-500")
                .success());
    }
}
