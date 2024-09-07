package com.nhnacademy.shoppingmall.product.domain;

import lombok.*;

@Getter
@Setter
@AllArgsConstructor
@ToString
@EqualsAndHashCode
public class Product {
    private int productId;
    private int price;
    private String name;
    private String description;
    private String thumbnailImg;
    private String detailImg;
}
