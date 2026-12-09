package com.yefeng.model.vo;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class OrderVO {
    private Long id;
    private Long userId;
    private String name;
    private BigDecimal price;
    private Integer num;
}
