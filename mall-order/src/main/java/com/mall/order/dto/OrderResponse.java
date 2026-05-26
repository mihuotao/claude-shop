package com.mall.order.dto;

import com.mall.order.entity.OmsOrder;
import com.mall.order.entity.OmsOrderItem;
import lombok.Data;

import java.util.List;

@Data
public class OrderResponse {
    private OmsOrder order;
    private List<OmsOrderItem> items;
}
