package com.nhnacademy.shoppingmall.order.exception;

public class OrderItemAlreadyExistException extends RuntimeException {
    private final int orderId;

    public OrderItemAlreadyExistException(int orderId) {
        this.orderId = orderId;
    }

    @Override
    public String getMessage() {
        return String.format("주문 %d에 대한 상품이 이미 존재합니다.", orderId);
    }
}
