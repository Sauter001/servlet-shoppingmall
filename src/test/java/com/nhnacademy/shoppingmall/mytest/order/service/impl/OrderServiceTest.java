package com.nhnacademy.shoppingmall.mytest.order.service.impl;

import com.nhnacademy.shoppingmall.order.domain.Order;
import com.nhnacademy.shoppingmall.order.repository.OrderRepository;
import com.nhnacademy.shoppingmall.order.service.OrderService;
import com.nhnacademy.shoppingmall.order.service.impl.OrderServiceImpl;
import com.nhnacademy.shoppingmall.user.exception.UserNotFoundException;
import com.nhnacademy.shoppingmall.user.repository.UserRepository;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.mockito.Mockito.times;

@Slf4j
@ExtendWith(MockitoExtension.class)
public class OrderServiceTest {
    OrderRepository orderRepository = Mockito.mock(OrderRepository.class);
    UserRepository userRepository = Mockito.mock(UserRepository.class);
    OrderService orderService;

    @BeforeEach
    void init() {
        orderService = new OrderServiceImpl(orderRepository, userRepository);
    }

    @Test
    void saveOrder() {
        Order order = new Order(1, "user1", LocalDateTime.now(), 20000, "대전", null);

        orderService.saveOrder(order);

        // save 메서드가 호출되었는지 확인
        Mockito.verify(orderRepository, times(1)).save(order);
    }

    @Test
    void saveOrder_negAmount() {
        Order order = new Order(1, "user1", LocalDateTime.now(), -200, "대전", null);

        Assertions.assertThrows(IllegalArgumentException.class, () -> orderService.saveOrder(order));
    }

    @Test
    void getOrdersByUserId() {
        String userId = "user1";
        List<Order> orders = List.of(new Order(1, "user1", LocalDateTime.now(), 20000, "대전", null));
        Mockito.when(userRepository.countByUserId(userId)).thenReturn(1);
        Mockito.when(orderRepository.findOrdersByUserId(userId)).thenReturn(orders);

        List<Order> result = orderService.getOrdersByUserId(userId);

        Assertions.assertEquals(orders, result);
    }

    @Test
    void getOrdersByUserId_UserNotFound() {
        String userId = "abc";

        Mockito.when(userRepository.countByUserId(userId)).thenReturn(0);

        Assertions.assertThrows(UserNotFoundException.class, () -> orderService.getOrdersByUserId(userId));
    }

    @Test
    void getOrderByOrderId_Success() {
        int orderId = 1;
        Order order = new Order(1, "user1", LocalDateTime.now(), 20000, "대전", null);
        Mockito.when(orderRepository.findOrderByOrderId(orderId)).thenReturn(Optional.of(order));

        Order result = orderService.getOrderByOrderId(orderId);

        Assertions.assertEquals(order, result);
    }

    @Test
    void getOrderByOrderId_OrderNotFound() {
        int orderId = 999;

        Mockito.when(orderRepository.findOrderByOrderId(orderId)).thenReturn(Optional.empty());

        Assertions.assertNull(orderService.getOrderByOrderId(orderId));
    }
}
