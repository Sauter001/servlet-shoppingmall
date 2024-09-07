package com.nhnacademy.shoppingmall.cart.exception;

import com.nhnacademy.shoppingmall.product.domain.Product;

public class CartItemAlreadyExistsException extends RuntimeException {
    Product product;

    public CartItemAlreadyExistsException(Product product) {
        this.product = product;
    }

    @Override
    public String getMessage() {
        return String.format("장바구니에 상품[%s]이 이미 존재합니다.", product.getName());
    }
}
