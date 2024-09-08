package com.nhnacademy.shoppingmall.mytest.order.repository.impl;

import com.nhnacademy.shoppingmall.common.mvc.transaction.DbConnectionThreadLocal;
import com.nhnacademy.shoppingmall.common.page.Page;
import com.nhnacademy.shoppingmall.order.domain.Order;
import com.nhnacademy.shoppingmall.order.repository.OrderRepository;
import com.nhnacademy.shoppingmall.order.repository.impl.OrderRepositoryImpl;
import com.nhnacademy.shoppingmall.product.domain.Product;
import com.nhnacademy.shoppingmall.product.repository.ProductRepository;
import com.nhnacademy.shoppingmall.product.repository.impl.ProductRepositoryImpl;
import com.nhnacademy.shoppingmall.user.domain.User;
import com.nhnacademy.shoppingmall.user.repository.UserRepository;
import com.nhnacademy.shoppingmall.user.repository.impl.UserRepositoryImpl;
import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.time.LocalDateTime;
import java.util.stream.Stream;

public class OrderRepositoryPagenationTest {
    ProductRepository productRepository = new ProductRepositoryImpl();
    OrderRepository orderRepository = new OrderRepositoryImpl();
    UserRepository userRepository = new UserRepositoryImpl();

    User testUser = new User(
            "user2", "user2", "123", "20020424", User.Auth.ROLE_USER, 100, LocalDateTime.now(), null
    );
    Product testProduct = new Product(0, 1000, "product", "상품", null, "product.jpg");

    private static Stream<? extends Arguments> paginationArguments() {
        return Stream.of(
                Arguments.of(1, 10),
                Arguments.of(2, 10),
                Arguments.of(3, 10),
                Arguments.of(4, 10),
                Arguments.of(5, 10),
                Arguments.of(6, 10),
                Arguments.of(7, 10),
                Arguments.of(8, 10),
                Arguments.of(9, 10),
                Arguments.of(10, 10),
                Arguments.of(11, 1)
        );
    }

    @BeforeEach
    void init() {
        DbConnectionThreadLocal.initialize();

        userRepository.save(testUser);
        productRepository.save(testProduct);

        for (int i = 1; i <= 101; i++) {
            Order order = new Order(0, testUser.getUserId(), LocalDateTime.now(), 2000, "addr", "detail");
            orderRepository.save(order);
        }
    }

    @AfterEach
    void tearDown() {
        DbConnectionThreadLocal.setSqlError(true);
        DbConnectionThreadLocal.reset();
    }

    @Test
    @DisplayName("전체 로우 수")
    void totalCount() {
        long actual = orderRepository.totalCountOfUserId(testUser.getUserId());
        Assertions.assertEquals(101, actual);
    }

    @ParameterizedTest(name = "{index} page {0}, rows{1}")
    @MethodSource("paginationArguments")
    void findAllByCategory(int page, int rows) {
        int pageSize = 10;

        Page<Order> resultPage = orderRepository.findAllOrdersByUserId(page, pageSize, testUser.getUserId());

        Assertions.assertNotNull(resultPage);
        Assertions.assertEquals(rows, resultPage.getContent().size()); // 예상된 아이템 수 확인
        Assertions.assertTrue(resultPage.getTotalCount() > 0); // 총 데이터 수 확인
    }
}
