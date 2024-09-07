package com.nhnacademy.shoppingmall.cart.domain;

import com.nhnacademy.shoppingmall.product.domain.Product;
import lombok.*;

@Getter
@Setter
@AllArgsConstructor
@EqualsAndHashCode
@ToString
public class CartItem {
    private Product product;
    private int quantity;
}
