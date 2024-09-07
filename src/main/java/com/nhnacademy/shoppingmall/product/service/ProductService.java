package com.nhnacademy.shoppingmall.product.service;

import com.nhnacademy.shoppingmall.category.domain.Category;
import com.nhnacademy.shoppingmall.product.domain.Product;

import java.util.List;

public interface ProductService {

    Product getProduct(int productId);

    List<Product> getAllProducts();

    List<Category> getCategoriesOfProduct(int productId);

    void saveProduct(Product product);

    void updateProduct(Product product);

    void putProductInCategory(int productId, int categoryId);

    void deleteProductInCategory(int productId, int categoryId);

    void deleteProduct(int productId);


}
