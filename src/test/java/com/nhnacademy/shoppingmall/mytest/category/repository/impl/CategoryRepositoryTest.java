package com.nhnacademy.shoppingmall.mytest.category.repository.impl;

import com.nhnacademy.shoppingmall.category.domain.Category;
import com.nhnacademy.shoppingmall.category.repository.CategoryRepository;
import com.nhnacademy.shoppingmall.category.repository.impl.CategoryRepositoryImpl;
import com.nhnacademy.shoppingmall.common.mvc.transaction.DbConnectionThreadLocal;
import com.nhnacademy.shoppingmall.product.domain.Product;
import com.nhnacademy.shoppingmall.product.repository.ProductRepository;
import com.nhnacademy.shoppingmall.product.repository.impl.ProductRepositoryImpl;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.util.List;
import java.util.Optional;

import static org.junit.Assert.assertEquals;
import static org.junit.jupiter.api.Assertions.*;

@Slf4j
public class CategoryRepositoryTest {
    ProductRepository productRepository = new ProductRepositoryImpl();
    CategoryRepository categoryRepository = new CategoryRepositoryImpl();
    Product testProduct;
    Category category1;
    Category category2;

    @BeforeEach
    void init() throws SQLException {
        DbConnectionThreadLocal.initialize();
        testProduct = new Product(0, 3000, "신라면", "특별 할인 5000->3000", null, "shinramen.png");
        category1 = new Category(0, "라면");
        category2 = new Category(0, "식품");

        productRepository.save(testProduct);
        categoryRepository.save(category1);
        categoryRepository.save(category2);
        productRepository.putProductInCategory(testProduct.getProductId(), category1.getCategoryId());
        productRepository.putProductInCategory(testProduct.getProductId(), category2.getCategoryId());
    }

    @AfterEach
    void tearDown() {
        DbConnectionThreadLocal.setSqlError(true);
        DbConnectionThreadLocal.reset();
    }

    @Test
    @DisplayName("id로 카테고리 찾기")
    void findByCategoryId() {
        Optional<Category> categoryOptional = categoryRepository.findByCategoryId(category1.getCategoryId());

        assertEquals(category1, categoryOptional.get());
    }

    @Test
    @DisplayName("모든 카테고리 찾기")
    void findAllCategories() {
        List<Category> categories = categoryRepository.findAllCategories();

        assertEquals(2, categories.size());
    }

    @Test
    @DisplayName("카테고리의 상품 찾기")
    void findProductsOfCategory() {
        List<Product> products = categoryRepository.findProductsOfCategory(category1.getCategoryId());
        assertEquals(1, products.size());
    }

    @Test
    @DisplayName("데이터 추가")
    void save() {
        Category category = new Category(0, "가전제품");
        int result = categoryRepository.save(category);
        assertAll(
                () -> assertEquals(1, result),
                () -> assertEquals(category, categoryRepository.findByCategoryId(category.getCategoryId()).get())
        );
    }

    @Test
    @DisplayName("중복 데이터 추가")
    void save_dup() {
        Throwable throwable = assertThrows(RuntimeException.class, () -> {
            categoryRepository.save(category2);
        });
        assertTrue(throwable.getMessage().contains(SQLIntegrityConstraintViolationException.class.getName()));
        log.debug("errorMessage:{}", throwable.getMessage());
    }

    @Test
    @DisplayName("카테고리 id로 삭제")
    void deleteByCategoryId() {
        int res = categoryRepository.deleteByCategoryId(category1.getCategoryId());

        assertAll(
                () -> assertEquals(1, res),
                () -> assertFalse(categoryRepository.findByCategoryId(category1.getCategoryId()).isPresent())
        );
    }

    @Test
    @DisplayName("카테고리 정보 업데이트")
    void update() {
        category1.setCategoryName("유제품");
        int res = categoryRepository.update(category1);
        assertAll(
                () -> assertEquals(1, res),
                () -> assertEquals(
                        "유제품",
                        categoryRepository.findByCategoryId(category1.getCategoryId()).get().getCategoryName()
                )
        );
    }
}
