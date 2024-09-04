package com.nhnacademy.shoppingmall.product.exception;

public class ProductNotInCategoryException extends RuntimeException {
    private int productId;

    public ProductNotInCategoryException(int productId) {
        this.productId = productId;
    }

    @Override
    public String getMessage() {
        return String.format("The product %d does not fall under any category.", productId);
    }
}
