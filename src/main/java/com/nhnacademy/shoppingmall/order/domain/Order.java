package com.nhnacademy.shoppingmall.order.domain;

import com.nhnacademy.shoppingmall.user.domain.User;
import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@AllArgsConstructor
@EqualsAndHashCode
@ToString
public class Order {
    private int orderId;
    private User user;
    private LocalDateTime orderDate;
    private int totalAmount;
}
