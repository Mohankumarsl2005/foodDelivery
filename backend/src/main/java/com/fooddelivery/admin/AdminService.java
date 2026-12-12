package com.fooddelivery.admin.service;

import com.fooddelivery.common.exception.NotFoundException;
import com.fooddelivery.food.repository.FoodItemRepository;
import com.fooddelivery.order.dto.OrderItemResponse;
import com.fooddelivery.order.dto.OrderResponse;
import com.fooddelivery.order.entity.Order;
import com.fooddelivery.order.entity.OrderStatus;
import com.fooddelivery.order.entity.OrderItem;
import com.fooddelivery.order.repository.OrderItemRepository;
import com.fooddelivery.order.repository.OrderRepository;
import com.fooddelivery.restaurant.repository.RestaurantRepository;
import com.fooddelivery.user.dto.UserResponse;
import com.fooddelivery.user.entity.User;
import com.fooddelivery.user.repository.UserRepository;

import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/** Platform-wide administration: statistics, users and orders. */
@Service
public class AdminService {

    private final UserRepository userRepository;
    private final RestaurantRepository restaurantRepository;
    private final FoodItemRepository foodItemRepository;
    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;

    public AdminService(
            UserRepository userRepository,
            RestaurantRepository restaurantRepository,
            FoodItemRepository foodItemRepository,
            OrderRepository orderRepository,
            OrderItemRepository orderItemRepository) {
        this.userRepository = userRepository;
        this.restaurantRepository = restaurantRepository;
        this.foodItemRepository = foodItemRepository;
        this.orderRepository = orderRepository;
        this.orderItemRepository = orderItemRepository;
    }

    public record AdminStatsResponse(
            long users,
            long restaurants,
            long foodItems,
            long orders,
            BigDecimal grossRevenue,
            LocalDateTime generatedAt
    ) {
    }

    @Transactional(readOnly = true)
    public AdminStatsResponse getStats() {
        BigDecimal revenue = orderRepository.sumTotalExcludingStatus(OrderStatus.CANCELLED);
        return new AdminStatsResponse(
                userRepository.count(),
                restaurantRepository.count(),
                foodItemRepository.count(),
                orderRepository.count(),
                revenue == null ? BigDecimal.ZERO : revenue,
                LocalDateTime.now());
    }

    @Transactional(readOnly = true)
    public List<UserResponse> getAllUsers() {
        return userRepository.findAll(Sort.by(Sort.Direction.DESC, "createdAt"))
                .stream()
                .map(UserResponse::from)
                .toList();
    }

    @Transactional
    public UserResponse setUserEnabled(Long userId, boolean enabled) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new NotFoundException("User not found: " + userId));
        user.setEnabled(enabled);
        return UserResponse.from(userRepository.save(user));
    }

    @Transactional(readOnly = true)
    public List<OrderResponse> getAllOrders() {
        Map<Long, List<OrderItem>> itemsByOrder = orderItemRepository.findAll().stream()
                .collect(Collectors.groupingBy(item -> item.getOrder().getId()));

        return orderRepository.findAll(Sort.by(Sort.Direction.DESC, "createdAt"))
                .stream()
                .map(order -> toOrderResponse(order, itemsByOrder.getOrDefault(order.getId(), List.of())))
                .toList();
    }

    private OrderResponse toOrderResponse(Order order, List<OrderItem> items) {
        return new OrderResponse(
                order.getId(),
                order.getUser().getId(),
                order.getTotalAmount(),
                order.getStatus(),
                order.getCreatedAt(),
                items.stream()
                        .map(item -> new OrderItemResponse(
                                item.getFoodItem().getId(),
                                item.getFoodItem().getName(),
                                item.getQuantity(),
                                item.getPrice(),
                                item.getPrice().multiply(BigDecimal.valueOf(item.getQuantity()))))
                        .toList());
    }
}
