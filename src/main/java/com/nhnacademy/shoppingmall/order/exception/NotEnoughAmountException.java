package com.nhnacademy.shoppingmall.order.exception;

public class NotEnoughAmountException extends RuntimeException {
    private int amount;

    public NotEnoughAmountException(int amount) {
        this.amount = amount;
    }

    @Override
    public String getMessage() {
        return String.format("비정상적 총 구매 금액: %d", amount);
    }
}
