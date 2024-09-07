package com.nhnacademy.shoppingmall.category.exception;

public class CategoryAlreadyExistsException extends RuntimeException {
    private final int categoryId;

    public CategoryAlreadyExistsException(int categoryId) {
        this.categoryId = categoryId;
    }

    @Override
    public String getMessage() {
        return String.format("Category %s already exists.", categoryId);
    }
}
