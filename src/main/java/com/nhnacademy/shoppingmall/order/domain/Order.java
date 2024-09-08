package com.nhnacademy.shoppingmall.order.domain;

import com.nhnacademy.shoppingmall.user.domain.User;
import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@AllArgsConstructor
@EqualsAndHashCode(exclude = "orderDate")
@ToString
public class Order {
    private int orderId;
    private String userId;
    private LocalDateTime orderDate;
    private int totalAmount;
    private String address;
    private String addressDetail;
}
