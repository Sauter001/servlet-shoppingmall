package com.nhnacademy.shoppingmall.category.service.impl;

import com.nhnacademy.shoppingmall.category.domain.Category;
import com.nhnacademy.shoppingmall.category.exception.CategoryAlreadyExistsException;
import com.nhnacademy.shoppingmall.category.exception.CategoryNotFoundException;
import com.nhnacademy.shoppingmall.category.repository.CategoryRepository;
import com.nhnacademy.shoppingmall.category.service.CategoryService;
import com.nhnacademy.shoppingmall.product.domain.Product;
import com.nhnacademy.shoppingmall.product.repository.ProductRepository;

import java.util.List;
import java.util.Optional;

public class CategoryServiceImpl implements CategoryService {
    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;

    public CategoryServiceImpl(ProductRepository productRepository, CategoryRepository categoryRepository) {
        this.productRepository = productRepository;
        this.categoryRepository = categoryRepository;
    }

    @Override
    public Category getCategory(int categoryId) {
        Optional<Category> categoryOptional = categoryRepository.findByCategoryId(categoryId);

        return categoryOptional.orElse(null);
    }

    @Override
    public List<Category> getAllCategories() {
        return categoryRepository.findAllCategories();
    }

    @Override
    public List<Product> getProductsOfCategory(int categoryId) {
        if (categoryRepository.countByCategoryId(categoryId) == 0) {
            throw new CategoryNotFoundException(categoryId);
        }
        List<Product> products = categoryRepository.findProductsOfCategory(categoryId);
        return products;
    }

    @Override
    public void saveCategory(Category category) {
        if (categoryRepository.countByCategoryId(category.getCategoryId()) > 0
                || categoryRepository.countByCategoryName(category.getCategoryName()) > 0) {
            throw new CategoryAlreadyExistsException(category.getCategoryId());
        }

        categoryRepository.save(category);
    }
}
