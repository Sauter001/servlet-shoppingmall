package com.nhnacademy.shoppingmall.product.repository;

import com.nhnacademy.shoppingmall.category.domain.Category;
import com.nhnacademy.shoppingmall.common.page.Page;
import com.nhnacademy.shoppingmall.product.domain.Product;

import java.util.List;
import java.util.Optional;

public interface ProductRepository {
    Optional<Product> findByProductId(int productId);

    List<Product> findAllProducts();

    List<Category> findCategoriesOfProduct(int productId);

    int save(Product product);

    int putProductInCategory(int productId, int categoryId);

    int deleteProductInCategory(int productId, int categoryId);

    int deleteByProductId(int productId);

    int update(Product product);

    int countByProductId(int productId);

    int countByProductName(String productName);

    long totalCount();

    long totalCountByCategory(int categoryId);

    Page<Product> findAll(int page, int pageSize);

    Page<Product> findAllByCategoryId(int page, int pageSize, int categoryId);
}
