package com.nhnacademy.shoppingmall.product.service.impl;

import com.nhnacademy.shoppingmall.category.domain.Category;
import com.nhnacademy.shoppingmall.category.exception.CategoryNotFoundException;
import com.nhnacademy.shoppingmall.category.repository.CategoryRepository;
import com.nhnacademy.shoppingmall.common.page.Page;
import com.nhnacademy.shoppingmall.product.domain.Product;
import com.nhnacademy.shoppingmall.product.exception.ProductAlreadyExistsException;
import com.nhnacademy.shoppingmall.product.exception.ProductNotFoundException;
import com.nhnacademy.shoppingmall.product.exception.ProductNotInCategoryException;
import com.nhnacademy.shoppingmall.product.repository.ProductRepository;
import com.nhnacademy.shoppingmall.product.service.ProductService;

import java.util.List;
import java.util.Optional;

public class ProductServiceImpl implements ProductService {
    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;

    public ProductServiceImpl(ProductRepository productRepository, CategoryRepository categoryRepository) {
        this.productRepository = productRepository;
        this.categoryRepository = categoryRepository;
    }

    @Override
    public Product getProduct(int productId) {
        Optional<Product> productOptional = productRepository.findByProductId(productId);

        return productOptional.orElse(null);
    }

    @Override
    public List<Product> getAllProducts() {
        return productRepository.findAllProducts();
    }

    @Override
    public List<Category> getCategoriesOfProduct(int productId) {
        if (productRepository.countByProductId(productId) == 0) {
            throw new ProductNotFoundException(productId);
        }

        List<Category> categories = productRepository.findCategoriesOfProduct(productId);
        if (categories.isEmpty()) {
            throw new ProductNotInCategoryException(productId);
        }
        return categories;
    }

    @Override
    public void saveProduct(Product product) {
        // Primary key가 auto imcrement
        // 가격 0 이상이 아닌 경우 예외
        if (product.getPrice() < 0) {
            throw new IllegalArgumentException("Price must be greater than or equal to 0");
        }

        if (productRepository.countByProductName(product.getName()) > 0) {
            throw new ProductAlreadyExistsException(product.getProductId());
        }

        productRepository.save(product);
    }

    @Override
    public void updateProduct(Product product) {
        // 가격 0 이상이 아닌 경우 예외
        if (product.getPrice() < 0) {
            throw new IllegalArgumentException("Price must be greater than or equal to 0");
        }

        if (productRepository.countByProductId(product.getProductId()) == 0) {
            throw new ProductNotFoundException(product.getProductId());
        }

        productRepository.update(product);
    }

    @Override
    public void putProductInCategory(int productId, int categoryId) {
        if (productRepository.countByProductId(productId) == 0) {
            throw new ProductNotFoundException(productId);
        }
        if (categoryRepository.countByCategoryId(categoryId) == 0) {
            throw new CategoryNotFoundException(categoryId);
        }

        productRepository.putProductInCategory(productId, categoryId);
    }

    @Override
    public void deleteProductInCategory(int productId, int categoryId) {
        if (productRepository.countByProductId(productId) == 0) {
            throw new ProductNotFoundException(productId);
        }

        if (categoryRepository.countByCategoryId(categoryId) == 0) {
            throw new CategoryNotFoundException(categoryId);
        }

        productRepository.deleteProductInCategory(productId, categoryId);
    }

    @Override
    public void deleteProduct(int productId) {
        if (productRepository.countByProductId(productId) == 0) {
            throw new ProductNotFoundException(productId);
        }

        productRepository.deleteByProductId(productId);
    }

    @Override
    public Page<Product> findAll(int page, int pageSize) {
        // page size는 1 이상이어야 함
        if (pageSize < 1) {
            throw new IllegalArgumentException("page 크기는 1 이상이어야 합니다: " + pageSize);
        }

        return productRepository.findAll(page, pageSize);
    }

    @Override
    public Page<Product> findAllByCategoryId(int page, int pageSize, int categoryId) {
        // page size는 1 이상이어야 함
        if (pageSize < 1) {
            throw new IllegalArgumentException("page 크기는 1 이상이어야 합니다: " + pageSize);
        }

        return productRepository.findAllByCategoryId(page, pageSize, categoryId);
    }
}
