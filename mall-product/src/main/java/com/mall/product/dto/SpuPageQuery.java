package com.mall.product.dto;

import lombok.Data;

@Data
public class SpuPageQuery {
    private Integer pageNum = 1;
    private Integer pageSize = 10;
    private Long categoryId;
    private Long brandId;
    private String keyword;
    private Integer status;
    private String orderBy;
}
