package com.fooddelivery.order;

import com.fooddelivery.food.entity.FoodItem;
import com.fooddelivery.food.repository.FoodItemRepository;
import com.fooddelivery.infrastructure.outbox.OutboxEvent;
import com.fooddelivery.infrastructure.outbox.OutboxRepository;
import com.fooddelivery.order.dto.CreateOrderRequest;
import com.fooddelivery.order.dto.OrderItemRequest;
import com.fooddelivery.order.dto.OrderResponse;
import com.fooddelivery.order.entity.Order;
import com.fooddelivery.order.entity.OrderStatus;
import com.fooddelivery.order.repository.OrderItemRepository;
import com.fooddelivery.order.repository.OrderRepository;
import com.fooddelivery.order.service.OrderService;
import com.fooddelivery.restaurant.entity.Restaurant;
import com.fooddelivery.user.entity.User;
import com.fooddelivery.user.repository.UserRepository;

import tools.jackson.databind.json.JsonMapper;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private OrderItemRepository orderItemRepository;

    @Mock
    private FoodItemRepository foodItemRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private OutboxRepository outboxRepository;

    @Spy
    private JsonMapper objectMapper = JsonMapper.builder().build();

    @InjectMocks
    private OrderService orderService;

    @Test
    void createOrder_shouldThrowUnauthorized_whenUserDoesNotExist() {
        when(userRepository.findByEmail("missing@example.com"))
                .thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> orderService.createOrder(null, "missing@example.com"));

        assertEquals(HttpStatus.UNAUTHORIZED, exception.getStatusCode());
        verify(orderRepository, never()).save(any());
    }

    @Test
    void createOrder_shouldRejectNullRequest() {
        User customer = mock(User.class);

        when(userRepository.findByEmail("customer@example.com"))
                .thenReturn(Optional.of(customer));
        when(customer.getRole()).thenReturn(User.Role.CUSTOMER);

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> orderService.createOrder(null, "customer@example.com"));

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());
        verify(orderRepository, never()).save(any());
        verifyNoInteractions(foodItemRepository);
    }

    @Test
    void createOrder_shouldRejectMixedRestaurants() {
        User customer = mock(User.class);
        when(userRepository.findByEmail("customer@example.com"))
                .thenReturn(Optional.of(customer));
        when(customer.getRole()).thenReturn(User.Role.CUSTOMER);

        Restaurant r1 = mock(Restaurant.class);
        Restaurant r2 = mock(Restaurant.class);
        when(r1.getId()).thenReturn(1L);
        when(r2.getId()).thenReturn(2L);

        FoodItem f1 = mock(FoodItem.class);
        when(f1.isAvailable()).thenReturn(true);
        when(f1.getRestaurant()).thenReturn(r1);
        when(f1.getPrice()).thenReturn(new BigDecimal("10.00"));

        FoodItem f2 = mock(FoodItem.class);
        when(f2.isAvailable()).thenReturn(true);
        when(f2.getRestaurant()).thenReturn(r2);

        when(foodItemRepository.findById(10L)).thenReturn(Optional.of(f1));
        when(foodItemRepository.findById(20L)).thenReturn(Optional.of(f2));

        CreateOrderRequest request = new CreateOrderRequest(List.of(
                new OrderItemRequest(10L, 1),
                new OrderItemRequest(20L, 1)));

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> orderService.createOrder(request, "customer@example.com"));

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());
        verify(orderRepository, never()).save(any());
    }

    @Test
    void createOrder_shouldSaveOrderWithCorrectTotalAndOutboxEvent() {
        User customer = mock(User.class);
        when(userRepository.findByEmail("customer@example.com"))
                .thenReturn(Optional.of(customer));
        when(customer.getRole()).thenReturn(User.Role.CUSTOMER);
        when(customer.getId()).thenReturn(7L);

        Restaurant restaurant = mock(Restaurant.class);
        when(restaurant.getId()).thenReturn(1L);

        FoodItem food = mock(FoodItem.class);
        when(foodItemRepository.findById(10L)).thenReturn(Optional.of(food));
        when(food.getId()).thenReturn(10L);
        when(food.getName()).thenReturn("Burger");
        when(food.getPrice()).thenReturn(new BigDecimal("100.00"));
        when(food.isAvailable()).thenReturn(true);
        when(food.getRestaurant()).thenReturn(restaurant);

        CreateOrderRequest request = new CreateOrderRequest(
                List.of(new OrderItemRequest(10L, 2)));

        when(orderRepository.save(any(Order.class))).thenAnswer(invocation -> {
            Order order = invocation.getArgument(0);
            order.setId(500L);
            return order;
        });

        OrderResponse response = orderService.createOrder(request, "customer@example.com");

        assertNotNull(response);
        assertEquals(new BigDecimal("200.00"), response.totalAmount());

        ArgumentCaptor<Order> orderCaptor = ArgumentCaptor.forClass(Order.class);
        verify(orderRepository).save(orderCaptor.capture());

        Order savedOrder = orderCaptor.getValue();
        assertEquals(500L, savedOrder.getId());
        assertEquals(customer, savedOrder.getUser());
        assertEquals(new BigDecimal("200.00"), savedOrder.getTotalAmount());
        assertEquals(OrderStatus.PLACED, savedOrder.getStatus());

        verify(orderItemRepository).saveAll(anyList());
        verify(outboxRepository).save(any(OutboxEvent.class));
    }
}
