package com.nhnacademy.shoppingmall.order.repository;

import com.nhnacademy.shoppingmall.common.page.Page;
import com.nhnacademy.shoppingmall.order.domain.Order;

import java.util.List;
import java.util.Optional;

public interface OrderRepository {
    int save(Order order);

    Optional<Order> findOrderByOrderId(int orderId);

    List<Order> findOrdersByUserId(String userId);

    int countByOrderId(int orderId);

    long totalCountOfUserId(String userId);

    Page<Order> findAllOrdersByUserId(int page, int pageSize, String userId);
}
