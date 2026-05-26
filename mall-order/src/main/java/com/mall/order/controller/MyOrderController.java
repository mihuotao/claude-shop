package com.mall.order.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.mall.common.result.Result;
import com.mall.order.entity.OmsOrder;
import com.mall.order.entity.OmsOrderItem;
import com.mall.order.mapper.OmsOrderItemMapper;
import com.mall.order.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/order/my")
@RequiredArgsConstructor
public class MyOrderController {

    private final OrderService orderService;
    private final OmsOrderItemMapper orderItemMapper;

    @GetMapping("/summary/{memberId}")
    public Result<Map<String, Object>> getOrderSummary(@PathVariable("memberId") Long memberId) {
        Map<String, Object> summary = new HashMap<>();

        long total = orderService.count(
                new LambdaQueryWrapper<OmsOrder>().eq(OmsOrder::getMemberId, memberId));
        long pendingPay = orderService.count(
                new LambdaQueryWrapper<OmsOrder>().eq(OmsOrder::getMemberId, memberId).eq(OmsOrder::getOrderStatus, 1));
        long pendingDeliver = orderService.count(
                new LambdaQueryWrapper<OmsOrder>().eq(OmsOrder::getMemberId, memberId).eq(OmsOrder::getOrderStatus, 2));
        long pendingReceive = orderService.count(
                new LambdaQueryWrapper<OmsOrder>().eq(OmsOrder::getMemberId, memberId).eq(OmsOrder::getOrderStatus, 3));
        long completed = orderService.count(
                new LambdaQueryWrapper<OmsOrder>().eq(OmsOrder::getMemberId, memberId).eq(OmsOrder::getOrderStatus, 4));

        summary.put("total", total);
        summary.put("pendingPay", pendingPay);
        summary.put("pendingDeliver", pendingDeliver);
        summary.put("pendingReceive", pendingReceive);
        summary.put("completed", completed);

        return Result.ok(summary);
    }

    @GetMapping("/list/{memberId}")
    public Result<Map<String, Object>> getOrderList(
            @PathVariable("memberId") Long memberId,
            @RequestParam(value = "status", required = false) Integer status,
            @RequestParam(value = "page", defaultValue = "1") Integer page,
            @RequestParam(value = "size", defaultValue = "10") Integer size) {

        LambdaQueryWrapper<OmsOrder> wrapper = new LambdaQueryWrapper<OmsOrder>()
                .eq(OmsOrder::getMemberId, memberId);
        if (status != null) {
            wrapper.eq(OmsOrder::getOrderStatus, status);
        }
        wrapper.orderByDesc(OmsOrder::getCreateTime);

        Page<OmsOrder> pageResult = orderService.page(new Page<>(page, size), wrapper);
        List<OmsOrder> orders = pageResult.getRecords();

        List<Map<String, Object>> result = new ArrayList<>();
        for (OmsOrder order : orders) {
            Map<String, Object> map = new HashMap<>();
            map.put("id", order.getId());
            map.put("orderNo", order.getOrderNo());
            map.put("orderStatus", order.getOrderStatus());
            map.put("totalAmount", order.getTotalAmount());
            map.put("payableAmount", order.getPayableAmount());
            map.put("receiverName", order.getReceiverName());
            map.put("createTime", order.getCreateTime());
            map.put("paymentTime", order.getPaymentTime());

            List<OmsOrderItem> items = orderItemMapper.selectList(
                    new LambdaQueryWrapper<OmsOrderItem>().eq(OmsOrderItem::getOrderId, order.getId()));
            List<Map<String, Object>> itemList = items.stream().map(item -> {
                Map<String, Object> im = new HashMap<>();
                im.put("id", item.getId());
                im.put("skuName", item.getSkuName());
                im.put("skuSpecs", item.getSkuSpecs());
                im.put("productImage", item.getProductImage());
                im.put("unitPrice", item.getUnitPrice());
                im.put("quantity", item.getQuantity());
                im.put("totalPrice", item.getTotalPrice());
                return im;
            }).collect(Collectors.toList());
            map.put("items", itemList);

            result.add(map);
        }

        Map<String, Object> response = new HashMap<>();
        response.put("records", result);
        response.put("total", pageResult.getTotal());
        response.put("page", page);
        response.put("size", size);

        return Result.ok(response);
    }
}
