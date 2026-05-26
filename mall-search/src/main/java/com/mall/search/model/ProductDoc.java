package com.mall.search.model;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class ProductDoc {
    private Long spuId;
    private String spuCode;
    private String spuName;
    private Long categoryId;
    private String categoryName;
    private Long brandId;
    private String brandName;
    private String description;
    private String mainImage;
    private Integer sales;
    private BigDecimal minPrice;
    private BigDecimal maxPrice;
}
