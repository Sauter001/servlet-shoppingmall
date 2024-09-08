package com.nhnacademy.shoppingmall.point.domain;

import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@AllArgsConstructor
@EqualsAndHashCode(exclude = "recordDate")
@ToString
public class PointHistory {
    private int historyId;
    private String userId;
    private int amount;
    private String description;
    private LocalDateTime recordDate;
}
