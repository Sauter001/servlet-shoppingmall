package com.nhnacademy.shoppingmall.mytest.product.repository.impl;

import com.nhnacademy.shoppingmall.category.domain.Category;
import com.nhnacademy.shoppingmall.category.repository.CategoryRepository;
import com.nhnacademy.shoppingmall.category.repository.impl.CategoryRepositoryImpl;
import com.nhnacademy.shoppingmall.common.mvc.transaction.DbConnectionThreadLocal;
import com.nhnacademy.shoppingmall.common.page.Page;
import com.nhnacademy.shoppingmall.product.domain.Product;
import com.nhnacademy.shoppingmall.product.repository.ProductRepository;
import com.nhnacademy.shoppingmall.product.repository.impl.ProductRepositoryImpl;
import com.nhnacademy.shoppingmall.user.domain.User;
import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.stream.Stream;

public class ProductRepositoryPaginationTest {
    ProductRepository productRepository = new ProductRepositoryImpl();
    CategoryRepository categoryRepository = new CategoryRepositoryImpl();

    Category category1;
    Category category2;

    // Arguments.of(page, rowCount), 11 page의 rowCount =1
    private static Stream<? extends Arguments> paginationArguments() {
        return Stream.of(
                Arguments.of(1, 10),
                Arguments.of(2, 10),
                Arguments.of(3, 10),
                Arguments.of(4, 10),
                Arguments.of(5, 10),
                Arguments.of(6, 1)
        );
    }

    private static Stream<? extends Arguments> paginationArguments2() {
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
        category1 = new Category(0, "c1");
        category2 = new Category(0, "c2");

        categoryRepository.save(category1);
        categoryRepository.save(category2);

        for (int i = 1; i <= 101; i++) {
            Product product = new Product(0, 1000, "상품" + i, "abcd", null, "product.png");
            productRepository.save(product);
            if (i % 2 > 0) {
                productRepository.putProductInCategory(product.getProductId(), category1.getCategoryId());
            } else {
                productRepository.putProductInCategory(product.getProductId(), category2.getCategoryId());
            }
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
        long actual = productRepository.totalCount();
        Assertions.assertEquals(101, actual);
    }

    @Test
    @DisplayName("카테고리 1의 전체 로우 수")
    void totalCountByCategory() {
        long actual = productRepository.totalCountByCategory(category1.getCategoryId());
        Assertions.assertEquals(51, actual);
    }

    @ParameterizedTest(name = "{index} page {0}, rows{1}")
    @MethodSource("paginationArguments")
    void findAllByCategory(int page, int rows) {
        int pageSize = 10;

        Page<Product> resultPage = productRepository.findAllByCategoryId(page, pageSize, category1.getCategoryId());

        Assertions.assertNotNull(resultPage);
        Assertions.assertEquals(rows, resultPage.getContent().size()); // 예상된 아이템 수 확인
        Assertions.assertTrue(resultPage.getTotalCount() > 0); // 총 데이터 수 확인
    }

    @ParameterizedTest(name = "{index} page {0}, rows {1}")
    @MethodSource("paginationArguments2")
    void findAll(int page, int rows) {
        int pageSize = 10;

        Page<Product> resultPage = productRepository.findAll(page, pageSize);

        Assertions.assertNotNull(resultPage);
        Assertions.assertEquals(rows, resultPage.getContent().size()); // 예상된 아이템 수 확인
        Assertions.assertTrue(resultPage.getTotalCount() > 0); // 총 데이터 수 확인
    }
}
