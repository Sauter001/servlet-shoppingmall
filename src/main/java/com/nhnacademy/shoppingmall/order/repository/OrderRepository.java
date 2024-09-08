package com.nhnacademy.shoppingmall.order.repository;

import com.nhnacademy.shoppingmall.order.domain.Order;
import com.nhnacademy.shoppingmall.order.domain.OrderItem;

import java.util.List;
import java.util.Optional;

public interface OrderRepository {
    int save(Order order);

    Optional<Order> findOrderByOrderId(int orderId);

    List<Order> findOrdersByUserId(String userId);

    int countByOrderId(int orderId);
}
