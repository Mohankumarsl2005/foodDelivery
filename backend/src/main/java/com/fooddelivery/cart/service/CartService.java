package com.fooddelivery.cart.service;

import com.fooddelivery.cart.dto.CartItemRequest;
import com.fooddelivery.cart.dto.CartItemUpdateRequest;
import com.fooddelivery.cart.dto.CartResponse;
import com.fooddelivery.cart.entity.Cart;
import com.fooddelivery.cart.entity.CartItem;
import com.fooddelivery.common.exception.ConflictException;
import com.fooddelivery.common.exception.NotFoundException;
import com.fooddelivery.food.entity.FoodItem;
import com.fooddelivery.infrastructure.redis.CartRedisKeys;
import com.fooddelivery.food.repository.FoodItemRepository;
import com.fooddelivery.order.dto.CreateOrderRequest;
import com.fooddelivery.order.dto.OrderItemRequest;
import com.fooddelivery.order.dto.OrderResponse;
import com.fooddelivery.order.service.OrderService;

import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;
import java.util.Optional;

/**
 * Redis-backed shopping cart. The cart keeps a price snapshot per item
 * and enforces the same-restaurant rule used when placing orders.
 */
@Service
public class CartService {

    private static final Duration CART_TTL = Duration.ofDays(7);
    private static final int MAX_QUANTITY_PER_ITEM = 100;

    private final RedisTemplate<String, Object> redisTemplate;
    private final FoodItemRepository foodItemRepository;
    private final OrderService orderService;

    public CartService(
            RedisTemplate<String, Object> redisTemplate,
            FoodItemRepository foodItemRepository,
            OrderService orderService) {
        this.redisTemplate = redisTemplate;
        this.foodItemRepository = foodItemRepository;
        this.orderService = orderService;
    }

    public CartResponse getCart(String email) {
        return CartResponse.from(loadCart(email));
    }

    public CartResponse addItem(String email, CartItemRequest request) {
        FoodItem food = loadAvailableFoodItem(request.foodItemId());

        Cart cart = loadCart(email);
        ensureSameRestaurant(cart, food);
        validateQuantity(request.quantity());

        cart.setRestaurantId(food.getRestaurant().getId());

        Optional<CartItem> existing = cart.getItems().stream()
                .filter(item -> item.getFoodItemId().equals(food.getId()))
                .findFirst();

        if (existing.isPresent()) {
            CartItem item = existing.get();
            int newQuantity = item.getQuantity() + request.quantity();
            if (newQuantity > MAX_QUANTITY_PER_ITEM) {
                throw new ConflictException(
                        "Cannot add more than " + MAX_QUANTITY_PER_ITEM + " units of one item");
            }
            item.setQuantity(newQuantity);
            // refresh the price snapshot with the current menu price
            item.setUnitPrice(food.getPrice());
        } else {
            cart.getItems().add(new CartItem(
                    food.getId(), food.getName(), food.getPrice(),
                    request.quantity(), food.getRestaurant().getId()));
        }

        save(email, cart);
        return CartResponse.from(cart);
    }

    public CartResponse updateItem(String email, Long foodItemId, CartItemUpdateRequest request) {
        Cart cart = loadCart(email);
        CartItem item = findItem(cart, foodItemId);

        if (request.quantity() > MAX_QUANTITY_PER_ITEM) {
            throw new ConflictException(
                    "Cannot add more than " + MAX_QUANTITY_PER_ITEM + " units of one item");
        }

        if (request.quantity() == 0) {
            cart.getItems().remove(item);
        } else {
            item.setQuantity(request.quantity());
        }

        if (cart.getItems().isEmpty()) {
            clear(email);
            cart = new Cart(email);
        } else {
            save(email, cart);
        }
        return CartResponse.from(cart);
    }

    public CartResponse removeItem(String email, Long foodItemId) {
        Cart cart = loadCart(email);
        cart.getItems().remove(findItem(cart, foodItemId));

        if (cart.getItems().isEmpty()) {
            clear(email);
            cart = new Cart(email);
        } else {
            save(email, cart);
        }
        return CartResponse.from(cart);
    }

    public void clear(String email) {
        redisTemplate.delete(key(email));
    }

    /** Converts the cart into an order, then empties the cart. */
    public OrderResponse checkout(String email) {
        Cart cart = loadCart(email);

        if (cart.getItems().isEmpty()) {
            throw new ConflictException("Cart is empty");
        }

        CreateOrderRequest request = new CreateOrderRequest(
                cart.getItems().stream()
                        .map(item -> new OrderItemRequest(item.getFoodItemId(), item.getQuantity()))
                        .toList());

        OrderResponse order = orderService.createOrder(request, email);
        clear(email);
        return order;
    }

    // ---- helpers ----

    private String key(String email) {
        return CartRedisKeys.forEmail(email);
    }

    private Cart loadCart(String email) {
        Object stored = redisTemplate.opsForValue().get(key(email));
        return stored instanceof Cart cart ? cart : new Cart(email);
    }

    private void save(String email, Cart cart) {
        cart.setUpdatedAt(Instant.now());
        redisTemplate.opsForValue().set(key(email), cart, CART_TTL);
    }

    private FoodItem loadAvailableFoodItem(Long foodItemId) {
        FoodItem food = foodItemRepository.findById(foodItemId)
                .orElseThrow(() -> new NotFoundException("Food item not found: " + foodItemId));

        if (!food.isAvailable()) {
            throw new ConflictException("Food item is unavailable: " + food.getName());
        }

        if (food.getPrice() == null || food.getPrice().signum() < 0) {
            throw new ConflictException("Food item has an invalid price");
        }
        return food;
    }

    private void ensureSameRestaurant(Cart cart, FoodItem food) {
        Long foodRestaurantId = food.getRestaurant() == null ? null : food.getRestaurant().getId();
        if (foodRestaurantId == null) {
            throw new ConflictException("Food item has no valid restaurant");
        }
        if (cart.getRestaurantId() != null && !cart.getRestaurantId().equals(foodRestaurantId)) {
            throw new ConflictException(
                    "Your cart already contains items from another restaurant. Clear it first.");
        }
    }

    private void validateQuantity(int quantity) {
        if (quantity < 1 || quantity > MAX_QUANTITY_PER_ITEM) {
            throw new ConflictException("Quantity must be between 1 and " + MAX_QUANTITY_PER_ITEM);
        }
    }

    private CartItem findItem(Cart cart, Long foodItemId) {
        return cart.getItems().stream()
                .filter(item -> item.getFoodItemId().equals(foodItemId))
                .findFirst()
                .orElseThrow(() -> new NotFoundException(
                        "Food item is not in your cart: " + foodItemId));
    }
}
