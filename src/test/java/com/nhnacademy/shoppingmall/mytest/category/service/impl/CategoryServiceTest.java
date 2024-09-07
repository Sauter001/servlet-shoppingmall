package com.nhnacademy.shoppingmall.mytest.category.service.impl;

import com.nhnacademy.shoppingmall.category.domain.Category;
import com.nhnacademy.shoppingmall.category.exception.CategoryAlreadyExistsException;
import com.nhnacademy.shoppingmall.category.exception.CategoryNotFoundException;
import com.nhnacademy.shoppingmall.category.repository.CategoryRepository;
import com.nhnacademy.shoppingmall.category.service.CategoryService;
import com.nhnacademy.shoppingmall.category.service.impl.CategoryServiceImpl;
import com.nhnacademy.shoppingmall.product.domain.Product;
import com.nhnacademy.shoppingmall.product.repository.ProductRepository;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;

@Slf4j
@ExtendWith(MockitoExtension.class)
public class CategoryServiceTest {
    ProductRepository productRepository = Mockito.mock(ProductRepository.class);
    CategoryRepository categoryRepository = Mockito.mock(CategoryRepository.class);
    CategoryService categoryService = new CategoryServiceImpl(productRepository, categoryRepository);
    Category category = new Category(1, "전자제품");
    Product testProduct1 = new Product(1, 10000, "무선마우스 블랙", "Logitech", null, "logitechmousem331-detail.jpg");
    Product testProduct2 = new Product(2, 20000, "무선마우스 화이트", "Logitech", null, "logitechmousem331-detail.jpg");

    @Test
    @DisplayName("카테고리 저장")
    void saveCategory() {
        Mockito.when(categoryRepository.countByCategoryId(anyInt())).thenReturn(0);
        Mockito.when(categoryRepository.save(any())).thenReturn(1);
        categoryService.saveCategory(category);

        Mockito.verify(categoryRepository, Mockito.times(1)).countByCategoryId(anyInt());
        Mockito.verify(categoryRepository, Mockito.times(1)).save(any());
    }

    @Test
    @DisplayName("존재하는 카테고리 저장")
    void saveCategory_exist() {
        Mockito.when(categoryRepository.countByCategoryId(category.getCategoryId())).thenReturn(1);
        Throwable throwable = Assertions.assertThrows(
                CategoryAlreadyExistsException.class,
                () -> categoryService.saveCategory(category)
        );
        log.debug("error:{}", throwable.getMessage());
    }

    @Test
    @DisplayName("특정 카테고리의 상품 나열")
    void getProductsOfCategory() {
        List<Product> mockProducts = List.of(testProduct1, testProduct2);
        Mockito.when(categoryRepository.countByCategoryId(category.getCategoryId())).thenReturn(1);
        Mockito.when(categoryRepository.findProductsOfCategory(category.getCategoryId())).thenReturn(mockProducts);

        // 두 상품이 category에 추가됐다고 가정
        List<Product> products = categoryService.getProductsOfCategory(category.getCategoryId());
        Assertions.assertEquals(2, products.size());
        Assertions.assertTrue(products.contains(testProduct1));
        Assertions.assertTrue(products.contains(testProduct2));

        Mockito.verify(categoryRepository, Mockito.times(1)).countByCategoryId(anyInt());
        Mockito.verify(categoryRepository, Mockito.times(1)).findProductsOfCategory(anyInt());
    }

    @Test
    @DisplayName("없는 카테고리의 상품 나열")
    void getProductsOfCategory_not_included() {
        Mockito.when(categoryRepository.countByCategoryId(category.getCategoryId())).thenReturn(0);

        Throwable throwable = Assertions.assertThrows(
                CategoryNotFoundException.class,
                () -> categoryService.getProductsOfCategory(category.getCategoryId())
        );

        log.debug("error: {}", throwable.getMessage());
    }
}
