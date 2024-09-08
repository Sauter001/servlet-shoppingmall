package com.nhnacademy.shoppingmall.order.exception;

public class OrderItemNotFoundException extends RuntimeException {
    private final int orderId;

    public OrderItemNotFoundException(int orderId) {
        this.orderId = orderId;
    }

    @Override
    public String getMessage() {
        return String.format("주문 %d에 대한 상품을 찾을 수 없습니다", orderId);
    }
}
