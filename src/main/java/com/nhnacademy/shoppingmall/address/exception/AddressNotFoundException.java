package com.nhnacademy.shoppingmall.address.exception;

public class AddressNotFoundException extends RuntimeException {
    private int addressId;

    public AddressNotFoundException(int addressId) {
        this.addressId = addressId;
    }

    @Override
    public String getMessage() {
        return String.format("Address %d doesn't exists", addressId);
    }
}
