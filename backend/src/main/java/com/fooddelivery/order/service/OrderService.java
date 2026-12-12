package com.fooddelivery.order.service;

import com.fooddelivery.common.exception.NotFoundException;
import com.fooddelivery.food.entity.FoodItem;
import com.fooddelivery.food.repository.FoodItemRepository;
import com.fooddelivery.infrastructure.outbox.OutboxEvent;
import com.fooddelivery.infrastructure.outbox.OutboxRepository;
import com.fooddelivery.order.dto.CreateOrderRequest;
import com.fooddelivery.order.dto.OrderItemAddRequest;
import com.fooddelivery.order.dto.OrderItemDetailResponse;
import com.fooddelivery.order.dto.OrderItemRequest;
import com.fooddelivery.order.dto.OrderItemResponse;
import com.fooddelivery.order.dto.OrderResponse;
import com.fooddelivery.order.entity.Order;
import com.fooddelivery.order.entity.OrderItem;
import com.fooddelivery.order.entity.OrderStatus;
import com.fooddelivery.order.event.OrderCreatedEvent;
import com.fooddelivery.order.repository.OrderItemRepository;
import com.fooddelivery.order.repository.OrderRepository;
import com.fooddelivery.user.entity.User;
import com.fooddelivery.user.repository.UserRepository;

import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final FoodItemRepository foodItemRepository;
    private final UserRepository userRepository;
    private final OutboxRepository outboxRepository;
    private final ObjectMapper objectMapper;

    public OrderService(
            OrderRepository orderRepository,
            OrderItemRepository orderItemRepository,
            FoodItemRepository foodItemRepository,
            UserRepository userRepository,
            OutboxRepository outboxRepository,
            ObjectMapper objectMapper) {

        this.orderRepository = orderRepository;
        this.orderItemRepository = orderItemRepository;
        this.foodItemRepository = foodItemRepository;
        this.userRepository = userRepository;
        this.outboxRepository = outboxRepository;
        this.objectMapper = objectMapper;
    }

    /**
     * Creates an order after validating customer, food items,
     * availability, duplicate items, and restaurant consistency.
     * The domain event goes to the transactional outbox, which a
     * scheduled publisher relays to Kafka after commit.
     */
    @Transactional
    public OrderResponse createOrder(
            CreateOrderRequest request,
            String authenticatedEmail) {

        User customer = userRepository
                .findByEmail(authenticatedEmail)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED,
                        "Authenticated user not found"));

        if (customer.getRole() != User.Role.CUSTOMER) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Only customers can create orders");
        }

        if (request == null
                || request.items() == null
                || request.items().isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "An order must contain at least one item");
        }

        Set<Long> requestedIds = new HashSet<>();
        List<OrderItem> orderItems = new ArrayList<>();
        List<OrderItemResponse> responseItems = new ArrayList<>();

        BigDecimal total = BigDecimal.ZERO;
        Long restaurantId = null;

        for (OrderItemRequest requested : request.items()) {

            if (requested == null
                    || requested.foodItemId() == null
                    || requested.foodItemId() <= 0
                    || requested.quantity() == null
                    || requested.quantity() <= 0
                    || requested.quantity() > 100) {

                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Invalid food item ID or quantity");
            }

            if (!requestedIds.add(requested.foodItemId())) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Duplicate food item IDs are not allowed");
            }

            FoodItem food = foodItemRepository
                    .findById(requested.foodItemId())
                    .orElseThrow(() -> new ResponseStatusException(
                            HttpStatus.NOT_FOUND,
                            "Food item not found: "
                                    + requested.foodItemId()));

            if (!food.isAvailable()) {
                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "Food item is unavailable: " + food.getName());
            }

            if (food.getRestaurant() == null
                    || food.getRestaurant().getId() == null) {
                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "Food item has no valid restaurant");
            }

            Long foodRestaurantId = food.getRestaurant().getId();

            if (restaurantId == null) {
                restaurantId = foodRestaurantId;
            } else if (!restaurantId.equals(foodRestaurantId)) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "All items in an order must belong "
                                + "to the same restaurant");
            }

            BigDecimal unitPrice = food.getPrice();

            if (unitPrice == null || unitPrice.signum() < 0) {
                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "Food item has an invalid price");
            }

            BigDecimal subtotal = unitPrice.multiply(
                    BigDecimal.valueOf(requested.quantity()));

            total = total.add(subtotal);

            OrderItem item = new OrderItem();
            item.setFoodItem(food);
            item.setQuantity(requested.quantity());
            item.setPrice(unitPrice);

            orderItems.add(item);

            responseItems.add(new OrderItemResponse(
                    food.getId(),
                    food.getName(),
                    requested.quantity(),
                    unitPrice,
                    subtotal
            ));
        }

        Order order = new Order();
        order.setUser(customer);
        order.setTotalAmount(total);
        order.setStatus(OrderStatus.PLACED);

        Order savedOrder = orderRepository.save(order);

        for (OrderItem item : orderItems) {
            item.setOrder(savedOrder);
        }

        orderItemRepository.saveAll(orderItems);

        OrderCreatedEvent event = new OrderCreatedEvent(
                savedOrder.getId(),
                customer.getId(),
                restaurantId,
                savedOrder.getTotalAmount(),
                savedOrder.getStatus().name(),
                savedOrder.getCreatedAt(),
                responseItems.stream()
                        .map(item -> new OrderCreatedEvent.Item(
                                item.foodItemId(),
                                item.foodItemName(),
                                item.quantity(),
                                item.unitPrice()
                        ))
                        .toList()
        );

        try {
            outboxRepository.save(new OutboxEvent(
                    "order",
                    savedOrder.getId().toString(),
                    "OrderCreatedEvent",
                    objectMapper.writeValueAsString(event)));
        } catch (JacksonException ex) {
            throw new IllegalStateException("Could not serialize order event", ex);
        }

        return new OrderResponse(
                savedOrder.getId(),
                customer.getId(),
                savedOrder.getTotalAmount(),
                savedOrder.getStatus(),
                savedOrder.getCreatedAt(),
                responseItems
        );
    }

    /** Orders of the authenticated customer, newest first. */
    @Transactional(readOnly = true)
    public List<OrderResponse> getMyOrders(String authenticatedEmail) {
        return orderRepository.findByUser_EmailOrderByIdDesc(authenticatedEmail)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public OrderResponse getOrderForUser(Long orderId, String authenticatedEmail) {
        Order order = orderRepository.findByIdAndUser_Email(orderId, authenticatedEmail)
                .orElseThrow(() -> new NotFoundException("Order not found for this user"));
        return toResponse(order);
    }

    private OrderResponse toResponse(Order order) {
        List<OrderItemResponse> items = orderItemRepository
                .findAllByOrder_Id(order.getId())
                .stream()
                .map(item -> new OrderItemResponse(
                        item.getFoodItem().getId(),
                        item.getFoodItem().getName(),
                        item.getQuantity(),
                        item.getPrice(),
                        item.getPrice().multiply(BigDecimal.valueOf(item.getQuantity()))))
                .toList();

        return new OrderResponse(
                order.getId(),
                order.getUser().getId(),
                order.getTotalAmount(),
                order.getStatus(),
                order.getCreatedAt(),
                items);
    }

    /**
     * Adds an item only when the customer owns the order,
     * the order is editable, and the restaurant matches.
     */
    @Transactional
    public OrderItemDetailResponse addOrderItem(
            OrderItemAddRequest request,
            String authenticatedEmail) {

        if (request == null
                || request.orderId() == null
                || request.orderId() <= 0
                || request.foodItemId() == null
                || request.foodItemId() <= 0
                || request.quantity() == null
                || request.quantity() <= 0
                || request.quantity() > 100) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid order item request");
        }

        Order order = orderRepository
                .findByIdAndUser_Email(
                        request.orderId(), authenticatedEmail)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Order not found for this user"));

        ensureOrderIsEditable(order);

        FoodItem foodItem = foodItemRepository
                .findById(request.foodItemId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Food item not found"));

        if (!foodItem.isAvailable()) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Food item is unavailable");
        }

        if (foodItem.getRestaurant() == null
                || foodItem.getRestaurant().getId() == null) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Food item has no valid restaurant");
        }

        List<OrderItem> existingItems =
                orderItemRepository.findAllByOrder_Id(order.getId());

        Long newRestaurantId = foodItem.getRestaurant().getId();

        for (OrderItem existingItem : existingItems) {

            Long existingRestaurantId = existingItem
                    .getFoodItem()
                    .getRestaurant()
                    .getId();

            if (!newRestaurantId.equals(existingRestaurantId)) {
                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "Cannot add an item because the order "
                                + "already contains items from "
                                + "another restaurant");
            }
        }

        if (orderItemRepository
                .findByOrder_IdAndFoodItem_Id(
                        order.getId(), foodItem.getId())
                .isPresent()) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "This food item is already in the order");
        }

        BigDecimal unitPrice = foodItem.getPrice();

        if (unitPrice == null || unitPrice.signum() < 0) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Food item has an invalid price");
        }

        OrderItem item = new OrderItem();
        item.setOrder(order);
        item.setFoodItem(foodItem);
        item.setQuantity(request.quantity());
        item.setPrice(unitPrice);

        OrderItem savedItem = orderItemRepository.saveAndFlush(item);

        recalculateTotal(order);

        return new OrderItemDetailResponse(
                savedItem.getId(),
                order.getId(),
                foodItem.getId(),
                foodItem.getName(),
                savedItem.getQuantity(),
                savedItem.getPrice(),
                savedItem.getPrice().multiply(
                        BigDecimal.valueOf(savedItem.getQuantity()))
        );
    }

    /**
     * Removes an item only while the order is editable.
     */
    @Transactional
    public void removeOrderItem(
            Long orderItemId,
            String authenticatedEmail) {

        OrderItem item = orderItemRepository
                .findByIdAndOrder_User_Email(
                        orderItemId, authenticatedEmail)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Order item not found"));

        Order order = item.getOrder();

        ensureOrderIsEditable(order);

        orderItemRepository.delete(item);
        orderItemRepository.flush();

        recalculateTotal(order);
    }

    private void ensureOrderIsEditable(Order order) {

        if (order.getStatus() != OrderStatus.PLACED) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Order items can only be changed "
                            + "while the order is PLACED");
        }
    }

    /**
     * Recalculates the total using persisted item prices.
     */
    private void recalculateTotal(Order order) {

        BigDecimal total = orderItemRepository
                .findAllByOrder_Id(order.getId())
                .stream()
                .map(item -> item.getPrice().multiply(
                        BigDecimal.valueOf(item.getQuantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        order.setTotalAmount(total);
        orderRepository.save(order);
    }
}
