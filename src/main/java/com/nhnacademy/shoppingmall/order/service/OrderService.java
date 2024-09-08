package com.nhnacademy.shoppingmall.order.service;

import com.nhnacademy.shoppingmall.common.page.Page;
import com.nhnacademy.shoppingmall.order.domain.Order;

import java.util.List;

public interface OrderService {
    void saveOrder(Order order);

    List<Order> getOrdersByUserId(String userId);

    Order getOrderByOrderId(int orderId);

    Page<Order> findAllByUserId(int page, int pageSize, String userId);
}
