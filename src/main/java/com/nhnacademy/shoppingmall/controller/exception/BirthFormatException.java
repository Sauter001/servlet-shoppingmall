package com.nhnacademy.shoppingmall.controller.exception;

public class BirthFormatException extends RuntimeException {
    private final String birthString;

    public BirthFormatException(String birthString) {
        this.birthString = birthString;
    }

    @Override
    public String getMessage() {
        return String.format("생일은 8자의 수로 만들어야합니다.: %s", birthString);
    }
}
