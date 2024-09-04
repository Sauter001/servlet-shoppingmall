package com.nhnacademy.shoppingmall.category.exception;

public class CategoryNotFoundException extends RuntimeException {
    private final int categoryId;

    public CategoryNotFoundException(int categoryId) {
        this.categoryId = categoryId;
    }

    @Override
    public String getMessage() {
        return String.format("Category %s doesn't exists", categoryId);
    }
}
