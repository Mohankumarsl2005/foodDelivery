package com.fooddelivery.order.repository;

import com.fooddelivery.order.entity.Order;
import com.fooddelivery.order.entity.OrderStatus;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public interface OrderRepository extends JpaRepository<Order, Long> {

    Optional<Order> findByIdAndUser_Email(Long id, String email);

    List<Order> findByUser_EmailOrderByIdDesc(String email);

    @Query("select coalesce(sum(o.totalAmount), 0) from Order o where o.status <> :status")
    BigDecimal sumTotalExcludingStatus(@Param("status") OrderStatus status);
}
