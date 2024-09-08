package com.nhnacademy.shoppingmall.mytest.order.repository.impl;

import com.nhnacademy.shoppingmall.common.mvc.transaction.DbConnectionThreadLocal;
import com.nhnacademy.shoppingmall.order.domain.Order;
import com.nhnacademy.shoppingmall.order.domain.OrderItem;
import com.nhnacademy.shoppingmall.order.repository.OrderItemRepository;
import com.nhnacademy.shoppingmall.order.repository.OrderRepository;
import com.nhnacademy.shoppingmall.order.repository.impl.OrderItemRepositoryImpl;
import com.nhnacademy.shoppingmall.order.repository.impl.OrderRepositoryImpl;
import com.nhnacademy.shoppingmall.product.domain.Product;
import com.nhnacademy.shoppingmall.product.repository.ProductRepository;
import com.nhnacademy.shoppingmall.product.repository.impl.ProductRepositoryImpl;
import com.nhnacademy.shoppingmall.user.domain.User;
import com.nhnacademy.shoppingmall.user.repository.UserRepository;
import com.nhnacademy.shoppingmall.user.repository.impl.UserRepositoryImpl;
import lombok.ToString;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.internal.matchers.Or;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.Assert.assertEquals;
import static org.junit.jupiter.api.Assertions.assertAll;

@Slf4j
public class OrderRepositoryTest {
    UserRepository userRepository = new UserRepositoryImpl();
    OrderRepository orderRepository = new OrderRepositoryImpl();
    OrderItemRepository orderItemRepository = new OrderItemRepositoryImpl();
    ProductRepository productRepository = new ProductRepositoryImpl();

    User testUser;
    Order testOrder;
    Product product1;
    Product product2;

    @BeforeEach
    void init() {
        DbConnectionThreadLocal.initialize();
        testUser = new User("user", "user", "123", "20020424", User.Auth.ROLE_USER, 1000, LocalDateTime.now(), null);
        product1 = new Product(1, 45000, "Mechanical Keyboard", "고성능 기계식 키보드", null,
                               "keyboard_detail1.jpg"
        );
        product2 = new Product(2, 55000, "Wireless Keyboard", "무선 키보드, 휴대용 디자인", null,
                               "keyboard_detail2.jpg"
        );
        testOrder = new Order(1, "user", LocalDateTime.now(), 100000, "대전", "충남대");
        userRepository.save(testUser);
        productRepository.save(product1);
        productRepository.save(product2);

        // 주문 아이템 저장
        orderRepository.save(testOrder);
        OrderItem orderItem1 = new OrderItem(testOrder.getOrderId(), product1.getProductId(), 2, 90000);
        OrderItem orderItem2 = new OrderItem(testOrder.getOrderId(), product2.getProductId(), 1, 90000);
        orderItemRepository.save(orderItem1);
        orderItemRepository.save(orderItem2);
    }

    @AfterEach
    void tearDown() {
        DbConnectionThreadLocal.setSqlError(true);
        DbConnectionThreadLocal.reset();
    }

    @Test
    @org.junit.jupiter.api.Order(1)
    void saveOrder() {
        Order order = new Order(2, "user", LocalDateTime.now(), 100000, "대전", "충남대");
        int res = orderRepository.save(order);

        assertAll(
                () -> Assertions.assertEquals(1, res),
                () -> Assertions.assertEquals(
                        order,
                        orderRepository.findOrderByOrderId(order.getOrderId()).get()
                )
        );
    }

    @Test
    @org.junit.jupiter.api.Order(3)
    void findOrderByOrderId() {
        Optional<Order> orderOptional = orderRepository.findOrderByOrderId(testOrder.getOrderId());
        assertEquals(testOrder, orderOptional.get());
    }

    @Test
    @org.junit.jupiter.api.Order(4)
    void findOrdersByUserId() {
        List<Order> orders = orderRepository.findOrdersByUserId("user");
        assertEquals(1, orders.size());
    }
}
