package com.fooddelivery.order.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import com.fooddelivery.order.entity.OrderItem;

@Repository
public interface OrderItemRepository extends JpaRepository<OrderItem, Long> {

    List<OrderItem> findAllByOrder_User_Email(String email);

    Optional<OrderItem> findByIdAndOrder_User_Email(Long id, String email);

    List<OrderItem> findAllByOrder_Id(Long orderId);

    Optional<OrderItem> findByOrder_IdAndFoodItem_Id(Long orderId, Long foodItemId);
}
