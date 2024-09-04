package com.nhnacademy.shoppingmall.product.exception;

public class ProductAlreadyExistsException extends RuntimeException {
    private final int productId;

    public ProductAlreadyExistsException(int productId) {
        this.productId = productId;
    }

    @Override
    public String getMessage() {
        return String.format("Product %s is already exists", productId);
    }
}
