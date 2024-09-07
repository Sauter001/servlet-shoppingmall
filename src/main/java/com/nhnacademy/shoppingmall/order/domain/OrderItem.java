package com.nhnacademy.shoppingmall.order.domain;

import lombok.*;

@Getter
@Setter
@AllArgsConstructor
@EqualsAndHashCode
@ToString
public class OrderItem {
    private int orderId;
    private int orderItemId;
    private int quantity;
    private int price;
}
