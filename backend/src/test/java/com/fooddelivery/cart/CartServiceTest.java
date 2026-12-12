package com.fooddelivery.cart;

import com.fooddelivery.cart.dto.CartItemRequest;
import com.fooddelivery.cart.entity.Cart;
import com.fooddelivery.cart.entity.CartItem;
import com.fooddelivery.cart.service.CartService;
import com.fooddelivery.common.exception.ConflictException;
import com.fooddelivery.common.exception.NotFoundException;
import com.fooddelivery.food.entity.FoodItem;
import com.fooddelivery.food.repository.FoodItemRepository;
import com.fooddelivery.order.service.OrderService;
import com.fooddelivery.restaurant.entity.Restaurant;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ValueOperations;

import java.math.BigDecimal;
import java.time.Duration;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CartServiceTest {

    @Mock
    private RedisTemplate<String, Object> redisTemplate;

    @Mock
    private ValueOperations<String, Object> valueOperations;

    @Mock
    private FoodItemRepository foodItemRepository;

    @Mock
    private OrderService orderService;

    private CartService cartService;

    @BeforeEach
    void setUp() {
        cartService = new CartService(redisTemplate, foodItemRepository, orderService);
    }

    private FoodItem food(long id, long restaurantId, String price) {
        Restaurant r = new Restaurant();
        r.setId(restaurantId);

        FoodItem f = new FoodItem();
        f.setId(id);
        f.setName("Item " + id);
        f.setPrice(new BigDecimal(price));
        f.setAvailable(true);
        f.setRestaurant(r);
        return f;
    }

    @Test
    void addItem_shouldRejectUnknownItem() {
        when(foodItemRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class, () -> cartService.addItem(
                "customer@example.com", new CartItemRequest(999L, 1)));
    }

    @Test
    void addItem_shouldRejectCrossRestaurant() {
        when(redisTemplate.opsForValue()).thenReturn(valueOperations);

        Cart existing = new Cart("customer@example.com");
        existing.setRestaurantId(2L);
        existing.setItems(List.of(new CartItem(20L, "Dosa", new BigDecimal("80"), 1, 2L)));
        when(valueOperations.get("fooddelivery:cart:customer@example.com")).thenReturn(existing);
        when(foodItemRepository.findById(10L)).thenReturn(Optional.of(food(10L, 1L, "60")));

        assertThrows(ConflictException.class, () -> cartService.addItem(
                "customer@example.com", new CartItemRequest(10L, 1)));
    }

    @Test
    void addItem_shouldSaveCartWithTtl() {
        when(redisTemplate.opsForValue()).thenReturn(valueOperations);
        when(valueOperations.get("fooddelivery:cart:customer@example.com")).thenReturn(null);
        when(foodItemRepository.findById(10L)).thenReturn(Optional.of(food(10L, 1L, "60.00")));

        cartService.addItem("customer@example.com", new CartItemRequest(10L, 2));

        @SuppressWarnings("unchecked")
        ArgumentCaptor<Object> cartCaptor = ArgumentCaptor.forClass(Object.class);
        verify(valueOperations).set(
                eq("fooddelivery:cart:customer@example.com"),
                cartCaptor.capture(),
                eq(Duration.ofDays(7)));

        Cart saved = (Cart) cartCaptor.getValue();
        assertEquals(1L, saved.getRestaurantId());
        assertEquals(1, saved.getItems().size());
        assertEquals(2, saved.getItems().get(0).getQuantity());
        assertEquals(new BigDecimal("60.00"), saved.getItems().get(0).getUnitPrice());
    }

    @Test
    void checkout_shouldRejectEmptyCart() {
        when(redisTemplate.opsForValue()).thenReturn(valueOperations);
        when(valueOperations.get(anyString())).thenReturn(null);

        assertThrows(ConflictException.class,
                () -> cartService.checkout("customer@example.com"));
        verifyNoInteractions(orderService);
    }
}
