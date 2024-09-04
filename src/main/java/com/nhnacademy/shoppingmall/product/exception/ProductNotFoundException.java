package com.nhnacademy.shoppingmall.product.exception;

public class ProductNotFoundException extends RuntimeException {
    private final int productId;

    public ProductNotFoundException(int productId) {
        this.productId = productId;
    }

    @Override
    public String getMessage() {
        return String.format("Product %d doesn't exists", productId);
    }
}
