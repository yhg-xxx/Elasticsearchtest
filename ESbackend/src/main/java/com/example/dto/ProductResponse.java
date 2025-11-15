package com.example.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class ProductResponse {
    private String id;
    private String name;
    private String category;
    private BigDecimal price;
    private Integer stock;
    private String description;
    private Boolean status;
    private String createTime;
}