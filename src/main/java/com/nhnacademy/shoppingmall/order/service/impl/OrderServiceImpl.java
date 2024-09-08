package com.nhnacademy.shoppingmall.order.service.impl;

import com.nhnacademy.shoppingmall.common.page.Page;
import com.nhnacademy.shoppingmall.order.domain.Order;
import com.nhnacademy.shoppingmall.order.exception.OrderNotFoundException;
import com.nhnacademy.shoppingmall.order.repository.OrderRepository;
import com.nhnacademy.shoppingmall.order.service.OrderService;
import com.nhnacademy.shoppingmall.user.exception.UserNotFoundException;
import com.nhnacademy.shoppingmall.user.repository.UserRepository;

import java.util.List;

public class OrderServiceImpl implements OrderService {
    private final OrderRepository orderRepository;
    private final UserRepository userRepository;

    public OrderServiceImpl(OrderRepository orderRepository, UserRepository userRepository) {
        this.orderRepository = orderRepository;
        this.userRepository = userRepository;
    }

    @Override
    public void saveOrder(Order order) {
        if (order.getTotalAmount() < 0) {
            throw new IllegalArgumentException("주문 금액은 0 이상이어야 합니다.");
        }

        orderRepository.save(order);
    }

    @Override
    public List<Order> getOrdersByUserId(String userId) {
        if (userRepository.countByUserId(userId) == 0) {
            throw new UserNotFoundException(userId);
        }

        return orderRepository.findOrdersByUserId(userId);
    }

    @Override
    public Order getOrderByOrderId(int orderId) {
        return orderRepository.findOrderByOrderId(orderId).orElse(null);
    }

    @Override
    public Page<Order> findAllByUserId(int page, int pageSize, String userId) {
        // page size는 1 이상이어야 함
        if (pageSize < 1) {
            throw new IllegalArgumentException("page 크기는 1 이상이어야 합니다: " + pageSize);
        }

        if (userRepository.countByUserId(userId) == 0) {
            throw new UserNotFoundException(userId);
        }

        return orderRepository.findAllOrdersByUserId(page, pageSize, userId);
    }
}
