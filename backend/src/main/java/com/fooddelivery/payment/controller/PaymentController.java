package com.fooddelivery.payment.controller;

import com.fooddelivery.payment.dto.PaymentResponse;
import com.fooddelivery.payment.entity.PaymentMethod;
import com.fooddelivery.payment.service.PaymentService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/payments")
public class PaymentController {

    private final PaymentService paymentService;

    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    @PostMapping("/order/{orderId}")
    public ResponseEntity<PaymentResponse> createPayment(
            @PathVariable Long orderId,
            @RequestParam PaymentMethod paymentMethod,
            Authentication authentication) {
        PaymentResponse response = PaymentResponse.from(
                paymentService.createPayment(orderId, paymentMethod, authentication.getName()));
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PostMapping("/{paymentId}/confirm")
    public ResponseEntity<PaymentResponse> confirmPayment(
            @PathVariable Long paymentId,
            Authentication authentication) {
        return ResponseEntity.ok(PaymentResponse.from(
                paymentService.confirmPayment(paymentId, authentication.getName())));
    }

    @GetMapping("/{paymentId}")
    public ResponseEntity<PaymentResponse> getPaymentById(
            @PathVariable Long paymentId,
            Authentication authentication) {
        return ResponseEntity.ok(PaymentResponse.from(
                paymentService.getPaymentById(paymentId, authentication.getName())));
    }

    @GetMapping("/order/{orderId}")
    public ResponseEntity<PaymentResponse> getPaymentByOrderId(
            @PathVariable Long orderId,
            Authentication authentication) {
        return ResponseEntity.ok(PaymentResponse.from(
                paymentService.getPaymentByOrderId(orderId, authentication.getName())));
    }
}
