package com.fooddelivery.order.service;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import com.fooddelivery.order.dto.OrderItemDetailResponse;
import com.fooddelivery.order.entity.Order;
import com.fooddelivery.order.entity.OrderItem;
import com.fooddelivery.order.repository.OrderItemRepository;

@Service
public class OrderItemService {

    private final OrderItemRepository orderItemRepository;

    public OrderItemService(OrderItemRepository orderItemRepository) {
        this.orderItemRepository = orderItemRepository;
    }

    @Transactional(readOnly = true)
    public List<OrderItemDetailResponse> getAllOrderItemsForUser(String email) {
        return orderItemRepository.findAllByOrder_User_Email(email)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public OrderItemDetailResponse getOrderItemForUser(Long id, String email) {
        OrderItem item = orderItemRepository
                .findByIdAndOrder_User_Email(id, email)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Order item not found"));

        return toResponse(item);
    }

    private OrderItemDetailResponse toResponse(OrderItem item) {
        BigDecimal subtotal = item.getPrice().multiply(
                BigDecimal.valueOf(item.getQuantity()));

        return new OrderItemDetailResponse(
                item.getId(),
                item.getOrder().getId(),
                item.getFoodItem().getId(),
                item.getFoodItem().getName(),
                item.getQuantity(),
                item.getPrice(),
                subtotal
        );
    }
}
