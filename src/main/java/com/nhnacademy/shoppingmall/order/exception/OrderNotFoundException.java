package com.nhnacademy.shoppingmall.order.exception;

public class OrderNotFoundException extends RuntimeException {
    private int orderId;

    public OrderNotFoundException(int orderId) {
        this.orderId = orderId;
    }

    @Override
    public String getMessage() {
        return String.format("주문 %d가 존재하지 않습니다.", orderId);
    }
}
