package com.nhnacademy.shoppingmall.address.domain;

import lombok.*;

@Getter
@Setter
@AllArgsConstructor
@EqualsAndHashCode
@ToString
public class Address {
    private int addressId;
    private String userId;
    private String address;
    private String addressDetail;
}
