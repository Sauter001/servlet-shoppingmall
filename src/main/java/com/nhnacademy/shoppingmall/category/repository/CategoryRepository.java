package com.nhnacademy.shoppingmall.category.repository;

import com.nhnacademy.shoppingmall.category.domain.Category;
import com.nhnacademy.shoppingmall.product.domain.Product;

import java.util.List;
import java.util.Optional;

public interface CategoryRepository {
    Optional<Category> findByCategoryId(int categoryId);

    List<Category> findAllCategories();

    List<Product> findProductsOfCategory(int categoryId);

    int save(Category category);

    int deleteByCategoryId(int categoryId);

    int update(Category category);

    int countByCategoryId(int categoryId);

    int countByCategoryName(String categoryName);
}
