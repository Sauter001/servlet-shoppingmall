package com.nhnacademy.shoppingmall.category.service;

import com.nhnacademy.shoppingmall.category.domain.Category;
import com.nhnacademy.shoppingmall.product.domain.Product;

import java.util.List;

public interface CategoryService {
    // 카테고리의 저장, 조회 지원
    Category getCategory(int categoryId);

    List<Category> getAllCategories();

    List<Product> getProductsOfCategory(int categoryId);

    void saveCategory(Category category);
}
