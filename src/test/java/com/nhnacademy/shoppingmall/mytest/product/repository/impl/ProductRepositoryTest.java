package com.nhnacademy.shoppingmall.mytest.product.repository.impl;

import com.nhnacademy.shoppingmall.category.domain.Category;
import com.nhnacademy.shoppingmall.category.repository.CategoryRepository;
import com.nhnacademy.shoppingmall.category.repository.impl.CategoryRepositoryImpl;
import com.nhnacademy.shoppingmall.common.mvc.transaction.DbConnectionThreadLocal;
import com.nhnacademy.shoppingmall.product.domain.Product;
import com.nhnacademy.shoppingmall.product.repository.ProductRepository;
import com.nhnacademy.shoppingmall.product.repository.impl.ProductRepositoryImpl;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.*;

import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.util.List;
import java.util.Optional;

import static org.junit.Assert.assertEquals;
import static org.junit.jupiter.api.Assertions.*;

@Slf4j
@TestMethodOrder(value = MethodOrderer.OrderAnnotation.class)
public class ProductRepositoryTest {
    ProductRepository productRepository = new ProductRepositoryImpl();
    CategoryRepository categoryRepository = new CategoryRepositoryImpl();
    Product testProduct1;
    Product testProduct2;
    Category category1;
    Category category2;

    @BeforeEach
    void init() throws SQLException {
        DbConnectionThreadLocal.initialize();
        testProduct1 = new Product(0, 10000, "무선마우스", "Logitech", null, "logitechmousem331-detail.jpg");
        testProduct2 = new Product(0, 3000, "신라면", "특별 할인 5000->3000", null, "shinramen.png");
        category1 = new Category(0, "라면");
        category2 = new Category(0, "식품");

        productRepository.save(testProduct1);
        productRepository.save(testProduct2);
        categoryRepository.save(category1);
        categoryRepository.save(category2);
        productRepository.putProductInCategory(testProduct2.getProductId(), category1.getCategoryId());
        productRepository.putProductInCategory(testProduct2.getProductId(), category2.getCategoryId());
    }

    @AfterEach
    void tearDown() {
        DbConnectionThreadLocal.setSqlError(true);
        DbConnectionThreadLocal.reset();
    }

    @Test
    @Order(1)
    @DisplayName("상품명으로 상품 찾기")
    void findByProductId() {
        Optional<Product> productOptional = productRepository.findByProductId(testProduct2.getProductId());
        System.out.println(productOptional.orElse(null));

        assertEquals(testProduct2, productOptional.get());
    }

    @Test
    @Order(2)
    @DisplayName("전체 상품 가져오기")
    void findAllProducts() {
        List<Product> productList = productRepository.findAllProducts();

        Assertions.assertEquals(2, productList.size());
    }

    @Test
    @Order(3)
    @DisplayName("상품의 카테고리 가져오기")
    void findCategoriesOfProduct() {
        List<Category> categoryList = productRepository.findCategoriesOfProduct(testProduct2.getProductId());
        assertEquals(2, categoryList.size());
    }

    @Test
    @Order(4)
    @DisplayName("데이터 추가")
    void save() {
        Product product = new Product(0, 20000, "사무용 키보드", "멤브레인", null, "membrain.jpg");
        int result = productRepository.save(product);
        assertAll(
                () -> assertEquals(1, result),
                () -> assertEquals(product, productRepository.findByProductId(product.getProductId()).get())
        );
    }

    @Test
    @Order(5)
    @DisplayName("중복 데이터 추가")
    void save_dup() {
        Throwable throwable = assertThrows(RuntimeException.class, () -> {
            productRepository.save(testProduct2);
        });
        assertTrue(throwable.getMessage().contains(SQLIntegrityConstraintViolationException.class.getName()));
        log.debug("errorMessage:{}", throwable.getMessage());
    }

    @Test
    @Order(5)
    @DisplayName("동일 상품명 추가")
    void save_dup_product_name() {
        Product productSameName = new Product(0, 3000, "신라면", null, null, "ramen");
        Throwable throwable = assertThrows(RuntimeException.class, () -> {
            productRepository.save(productSameName);
        });
        assertTrue(throwable.getMessage().contains(SQLIntegrityConstraintViolationException.class.getName()));
        log.debug("errorMessage:{}", throwable.getMessage());
    }

    @Test
    @Order(7)
    @DisplayName("상품명 기준으로 삭제")
    void deleteByProductName() {
        int result = productRepository.deleteByProductId(testProduct2.getProductId());
        assertAll(
                () -> Assertions.assertEquals(1, result),
                () -> assertFalse(productRepository.findByProductId(testProduct2.getProductId()).isPresent())
        );
    }

    @Test
    @Order(8)
    @DisplayName("상품 수정")
    void update() {
        testProduct2.setName("진라면");
        testProduct2.setPrice(20_0000);
        testProduct2.setDescription(null);

        int result = productRepository.update(testProduct2);
        assertAll(
                () -> Assertions.assertEquals(1, result),
                () -> Assertions.assertEquals(
                        testProduct2,
                        productRepository.findByProductId(testProduct2.getProductId()).get()
                )
        );
    }

    @Test
    @Order(9)
    @DisplayName("상품을 카테고리에 추가")
    void putProductInCategory() {
        Category category = new Category(0, "전자제품");
        categoryRepository.save(category);
        productRepository.putProductInCategory(testProduct1.getProductId(), category.getCategoryId());
        assertEquals(
                productRepository.findCategoriesOfProduct(testProduct1.getProductId()).get(0).getCategoryId(),
                category.getCategoryId()
        );
    }

    @Test
    @Order(10)
    @DisplayName("해당 상품명의 개수 조회")
    void countByProductName() {
        assertEquals(1, productRepository.countByProductName("신라면"));
    }

    @Test
    @Order(11)
    @DisplayName("카테고리에 해당하는 상품 삭제")
    void deleteProductInCategory() {
        List<Category> beforeCategoryList = productRepository.findCategoriesOfProduct(testProduct2.getProductId());
        int result = productRepository.deleteProductInCategory(testProduct2.getProductId(), category1.getCategoryId());
        assertAll(
                () -> Assertions.assertEquals(1, result),
                () -> assertEquals(
                        beforeCategoryList.size() - 1,
                        productRepository.findCategoriesOfProduct(testProduct2.getProductId()).size()
                )
        );
    }
}
