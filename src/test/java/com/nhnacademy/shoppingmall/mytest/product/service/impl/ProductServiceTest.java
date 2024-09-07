package com.nhnacademy.shoppingmall.mytest.product.service.impl;

import com.nhnacademy.shoppingmall.category.exception.CategoryNotFoundException;
import com.nhnacademy.shoppingmall.category.domain.Category;
import com.nhnacademy.shoppingmall.category.repository.CategoryRepository;
import com.nhnacademy.shoppingmall.product.domain.Product;
import com.nhnacademy.shoppingmall.product.exception.ProductAlreadyExistsException;
import com.nhnacademy.shoppingmall.product.exception.ProductNotFoundException;
import com.nhnacademy.shoppingmall.product.exception.ProductNotInCategoryException;
import com.nhnacademy.shoppingmall.product.repository.ProductRepository;
import com.nhnacademy.shoppingmall.product.service.ProductService;
import com.nhnacademy.shoppingmall.product.service.impl.ProductServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.*;

@Slf4j
@ExtendWith(MockitoExtension.class)
public class ProductServiceTest {
    ProductRepository productRepository = Mockito.mock(ProductRepository.class);
    CategoryRepository categoryRepository = Mockito.mock(CategoryRepository.class);
    ProductService productService = new ProductServiceImpl(productRepository, categoryRepository);
    Product testProduct = new Product(1, 10000, "무선마우스", "Logitech", null, "logitechmousem331-detail.jpg");

    @Test
    @DisplayName("상품 저장")
    void saveProduct() {
        Mockito.when(productRepository.countByProductName(anyString())).thenReturn(0);
        Mockito.when(productRepository.save(any())).thenReturn(1);
        productService.saveProduct(testProduct);

        Mockito.verify(productRepository, Mockito.times(1)).countByProductName(anyString());
        Mockito.verify(productRepository, Mockito.times(1)).save(any());
    }

    @Test
    @DisplayName("존재하는 상품 저장")
    void saveProduct_exist() {
        Mockito.when(productRepository.countByProductName(anyString())).thenReturn(1);
        Throwable throwable = assertThrows(ProductAlreadyExistsException.class, () -> {
            productService.saveProduct(testProduct);
        });
        log.debug("error:{}", throwable.getMessage());
    }

    @Test
    @DisplayName("음수 가격 상품 저장")
    void saveProduct_neg() {
        Product productNeg = new Product(0, -10, "상품2", null, null, "product.jpg");
        Mockito.when(productRepository.countByProductName(anyString())).thenReturn(0);
        Throwable throwable = assertThrows(IllegalArgumentException.class, () -> {
            productService.saveProduct(productNeg);
        });
        log.debug("error:{}", throwable.getMessage());
    }

    @Test
    void getProduct() {
        Mockito.when(productRepository.findByProductId(anyInt())).thenReturn(Optional.of(testProduct));
        productService.getProduct(testProduct.getProductId());
        Mockito.verify(productRepository, Mockito.times(1)).findByProductId(anyInt());
    }

    @Test
    @DisplayName("존재하지 않는 상품")
    void getProduct_not_found() {
        Mockito.when(productRepository.findByProductId(anyInt())).thenReturn(Optional.empty());
        Product product = productService.getProduct(testProduct.getProductId());
        Assertions.assertNull(product);
    }

    @Test
    void getAllProduct() {
        List<Product> mockProducts = List.of(
                testProduct,
                new Product(1, 100, "신라면", null, null, "ramen.png")
        );
        Mockito.when(productRepository.findAllProducts()).thenReturn(mockProducts);
        List<Product> actual = productService.getAllProducts();
        Assertions.assertEquals(2, actual.size());
        Mockito.verify(productRepository, Mockito.times(1)).findAllProducts();
    }

    @Test
    @DisplayName("상품의 카테고리 찾기")
    void getCategoriesOfProduct() {
        List<Category> mockCategories = List.of(
                new Category(1, "라면"),
                new Category(2, "식품")
        );
        Mockito.when(productRepository.findCategoriesOfProduct(testProduct.getProductId())).thenReturn(mockCategories);
        Mockito.when(productRepository.countByProductId(testProduct.getProductId())).thenReturn(1);
        List<Category> categories = productService.getCategoriesOfProduct(testProduct.getProductId());

        Assertions.assertEquals(2, categories.size());
        Assertions.assertEquals("라면", categories.get(0).getCategoryName());
        Assertions.assertEquals("식품", categories.get(1).getCategoryName());
    }

    @Test
    @DisplayName("아무 카테고리에도 속하지 않는 상품 조회")
    void getCategoriesOfProduct_not_included() {
        Mockito.when(productRepository.findCategoriesOfProduct(testProduct.getProductId())).thenReturn(Collections.emptyList());
        Mockito.when(productRepository.countByProductId(testProduct.getProductId())).thenReturn(1);

        Throwable throwable = assertThrows(ProductNotInCategoryException.class, () -> {
            productService.getCategoriesOfProduct(testProduct.getProductId());
        });
        log.debug("error: {}", throwable.getMessage());
    }

    @Test
    @DisplayName("없는 상품의 카테고리 조회")
    void getCategoriesOfProduct_not_found() {
        Mockito.when(productRepository.countByProductId(testProduct.getProductId())).thenReturn(0);

        Throwable throwable = assertThrows(ProductNotFoundException.class, () -> {
            productService.getCategoriesOfProduct(testProduct.getProductId());
        });
        log.debug("error: {}", throwable.getMessage());
    }

    @Test
    void putProductInCategory() {
        // 제품과 카테고리가 존재하는 경우
        Category category = new Category(1, "라면");
        Mockito.when(productRepository.countByProductId(testProduct.getProductId())).thenReturn(1);
        Mockito.when(categoryRepository.countByCategoryId(category.getCategoryId())).thenReturn(1);

        // 카테고리에 제품 추가
        productService.putProductInCategory(1, 1);

        // 검증: 해당 메서드가 제대로 호출되었는지 확인
        Mockito.verify(productRepository, Mockito.times(1)).putProductInCategory(1, 1);
    }

    @Test
    void putProductInCategory_product_not_found() {
        Category category = new Category(1, "라면");
        // 제품이 존재하지 않는 경우
        Mockito.when(categoryRepository.countByCategoryId(category.getCategoryId())).thenReturn(1);
        Mockito.when(productRepository.countByProductId(testProduct.getProductId())).thenReturn(0);

        // 제품 추가 시 예외 발생 확인
        Assertions.assertThrows(ProductNotFoundException.class, () -> productService.putProductInCategory(1, 1));
    }

    @Test
    void putProductInCategory_category_not_found() {
        // 카테고리가 존재하지 않는 경우
        Mockito.when(categoryRepository.countByCategoryId(1)).thenReturn(0);
        Mockito.when(productRepository.countByProductId(testProduct.getProductId())).thenReturn(1);

        // 카테고리 추가 시 예외 발생 확인
        Assertions.assertThrows(
                CategoryNotFoundException.class,
                () -> productService.putProductInCategory(testProduct.getProductId(), 1)
        );
    }

    @Test
    void updateProduct() {
        Mockito.when(productRepository.countByProductId(anyInt())).thenReturn(1);
        Mockito.when(productRepository.update(testProduct)).thenReturn(1);
        productService.updateProduct(testProduct);
        Mockito.verify(productRepository, Mockito.times(1)).update(any());
        Mockito.verify(productRepository, Mockito.times(1)).countByProductId(anyInt());
    }

    @Test
    @DisplayName("없는 상품 업데이트")
    void updateProduct_not_found() {
        Mockito.when(productRepository.countByProductId(anyInt())).thenReturn(0);
        Mockito.when(productRepository.update(testProduct)).thenReturn(0);
        assertThrows(ProductNotFoundException.class, () -> {
            productService.updateProduct(testProduct);
        });
    }

    @Test
    @DisplayName("상품 삭제")
    void deleteProduct() {
        Mockito.when(productRepository.deleteByProductId(anyInt())).thenReturn(1);
        Mockito.when(productRepository.countByProductId(anyInt())).thenReturn(1);

        productService.deleteProduct(testProduct.getProductId());

        Mockito.verify(productRepository, Mockito.times(1)).deleteByProductId(anyInt());
        Mockito.verify(productRepository, Mockito.times(1)).countByProductId(anyInt());
    }

    @Test
    @DisplayName("존재하지 않는 상품 삭제")
    void deleteProduct_not_found() {
        Mockito.when(productRepository.deleteByProductId(anyInt())).thenReturn(0);
        Mockito.when(productRepository.countByProductId(anyInt())).thenReturn(0);

        Throwable throwable = assertThrows(ProductNotFoundException.class, () -> {
            productService.deleteProduct(testProduct.getProductId());
        });
        log.debug("error:{}", throwable.getMessage());
    }

    @Test
    @DisplayName("상품의 카테고리 삭제")
    void deleteProductInCategory() {
        List<Category> mockCategories = List.of(
                new Category(1, "라면"),
                new Category(2, "식품")
        );
        Mockito.when(productRepository.findCategoriesOfProduct(testProduct.getProductId())).thenReturn(mockCategories);
        Mockito.when(productRepository.countByProductId(testProduct.getProductId())).thenReturn(1);
        Mockito.when(categoryRepository.countByCategoryId(1)).thenReturn(1);
        productService.deleteProductInCategory(testProduct.getProductId(), 1);

        List<Category> afterCategory = List.of(new Category(2, "식품"));
        Mockito.when(productRepository.findCategoriesOfProduct(testProduct.getProductId())).thenReturn(afterCategory);

        Assertions.assertEquals(1, afterCategory.size());
        Assertions.assertEquals("식품", afterCategory.get(0).getCategoryName());
    }
}
