
package com.fooddelivery.order.controller;

import java.util.List;

import com.fooddelivery.order.service.OrderService;
import jakarta.validation.Valid;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import com.fooddelivery.order.dto.OrderItemAddRequest;
import com.fooddelivery.order.dto.OrderItemDetailResponse;
import com.fooddelivery.order.service.OrderItemService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/order-items")
public class OrderItemController {

    private final OrderItemService orderItemService;
    private final OrderService orderService;

    public OrderItemController(
            OrderItemService orderItemService,
            OrderService orderService) {
        this.orderItemService = orderItemService;
        this.orderService = orderService;
    }

    @GetMapping
    public List<OrderItemDetailResponse> getAllOrderItems(
            Authentication authentication) {
        return orderItemService.getAllOrderItemsForUser(
                getAuthenticatedEmail(authentication));
    }

    @GetMapping("/{id}")
    public OrderItemDetailResponse getOrderItemById(
            @PathVariable Long id,
            Authentication authentication) {
        return orderItemService.getOrderItemForUser(
                id, getAuthenticatedEmail(authentication));
    }

    @PostMapping
    public OrderItemDetailResponse createOrderItem(
            @Valid @RequestBody OrderItemAddRequest request,
            Authentication authentication) {
        return orderService.addOrderItem(
                request, getAuthenticatedEmail(authentication));
    }

    @DeleteMapping("/{id}")
    public void deleteOrderItem(
            @PathVariable Long id,
            Authentication authentication) {
        orderService.removeOrderItem(
                id, getAuthenticatedEmail(authentication));
    }

    private String getAuthenticatedEmail(Authentication authentication) {
        if (authentication == null
                || !authentication.isAuthenticated()
                || authentication.getName() == null
                || authentication.getName().isBlank()
                || "anonymousUser".equals(authentication.getName())) {
            throw new AccessDeniedException("Authentication is required");
        }

        return authentication.getName();
    }
}
