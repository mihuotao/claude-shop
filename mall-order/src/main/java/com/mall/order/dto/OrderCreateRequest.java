package com.mall.order.dto;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
public class OrderCreateRequest {
    @NotEmpty private List<OrderItemRequest> items;
    private Long addressId;
    private Long userCouponId;
    private String remark;
    private Integer payType;
    private Integer sourceType = 1;

    @Data
    public static class OrderItemRequest {
        @NotNull private Long skuId;
        @NotNull private Integer quantity;
    }
}
