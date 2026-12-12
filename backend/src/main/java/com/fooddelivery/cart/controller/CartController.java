package com.fooddelivery.cart.controller;

import com.fooddelivery.cart.dto.CartItemRequest;
import com.fooddelivery.cart.dto.CartItemUpdateRequest;
import com.fooddelivery.cart.dto.CartResponse;
import com.fooddelivery.cart.service.CartService;
import com.fooddelivery.common.response.ApiResponse;
import com.fooddelivery.common.util.AuthUtils;
import com.fooddelivery.order.dto.OrderResponse;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.fooddelivery.cart.entity.Cart;

@RestController
@RequestMapping("/api/cart")
public class CartController {

    private final CartService cartService;

    public CartController(CartService cartService) {
        this.cartService = cartService;
    }

    @GetMapping
    public CartResponse getCart(Authentication authentication) {
        return cartService.getCart(AuthUtils.requireEmail(authentication));
    }

    @PostMapping("/items")
    public CartResponse addItem(
            @Valid @RequestBody CartItemRequest request,
            Authentication authentication) {
        return cartService.addItem(AuthUtils.requireEmail(authentication), request);
    }

    @PutMapping("/items/{foodItemId}")
    public CartResponse updateItem(
            @PathVariable Long foodItemId,
            @Valid @RequestBody CartItemUpdateRequest request,
            Authentication authentication) {
        return cartService.updateItem(AuthUtils.requireEmail(authentication), foodItemId, request);
    }

    @DeleteMapping("/items/{foodItemId}")
    public CartResponse removeItem(
            @PathVariable Long foodItemId,
            Authentication authentication) {
        return cartService.removeItem(AuthUtils.requireEmail(authentication), foodItemId);
    }

    @DeleteMapping
    public ApiResponse<Void> clearCart(Authentication authentication) {
        cartService.clear(AuthUtils.requireEmail(authentication));
        return ApiResponse.ok("Cart cleared");
    }

    @PostMapping("/checkout")
    public ResponseEntity<OrderResponse> checkout(Authentication authentication) {
        OrderResponse order = cartService.checkout(AuthUtils.requireEmail(authentication));
        return ResponseEntity.status(HttpStatus.CREATED).body(order);
    }
}
