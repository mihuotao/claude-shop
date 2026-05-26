package com.mall.order.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.mall.order.dto.OrderCreateRequest;
import com.mall.order.dto.OrderResponse;
import com.mall.order.entity.OmsOrder;

public interface OrderService extends IService<OmsOrder> {
    String createOrder(OrderCreateRequest request, Long memberId);
    OrderResponse getOrderDetail(Long orderId);
    void cancelOrder(Long orderId, String reason);
    void paySuccess(Long orderId);
    void deliverOrder(Long orderId);
    void confirmReceive(Long orderId);
    Page<OmsOrder> pageByMember(Long memberId, int pageNum, int pageSize);
}
