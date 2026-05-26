package com.mall.order.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.mall.common.context.RequestContext;
import com.mall.common.result.Result;
import com.mall.order.dto.OrderCreateRequest;
import com.mall.order.dto.OrderResponse;
import com.mall.order.entity.OmsOrder;
import com.mall.order.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/order")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    @PostMapping("/create")
    public Result<String> create(@RequestBody OrderCreateRequest request) {
        String orderNo = orderService.createOrder(request, RequestContext.getUserId());
        return Result.ok("下单成功", orderNo);
    }

    @GetMapping("/{id}")
    public Result<OrderResponse> detail(@PathVariable Long id) {
        return Result.ok(orderService.getOrderDetail(id));
    }

    @GetMapping("/page")
    public Result<Page<OmsOrder>> page(@RequestParam(defaultValue = "1") int pageNum,
                                        @RequestParam(defaultValue = "10") int pageSize) {
        return Result.ok(orderService.pageByMember(RequestContext.getUserId(), pageNum, pageSize));
    }

    @PostMapping("/{id}/cancel")
    public Result<Void> cancel(@PathVariable Long id, @RequestParam(defaultValue = "用户取消") String reason) {
        orderService.cancelOrder(id, reason);
        return Result.ok();
    }

    @PostMapping("/{id}/pay-success")
    public Result<Void> paySuccess(@PathVariable Long id) {
        orderService.paySuccess(id);
        return Result.ok();
    }

    @PostMapping("/{id}/deliver")
    public Result<Void> deliver(@PathVariable Long id) {
        orderService.deliverOrder(id);
        return Result.ok();
    }

    @PostMapping("/{id}/confirm-receive")
    public Result<Void> confirmReceive(@PathVariable Long id) {
        orderService.confirmReceive(id);
        return Result.ok();
    }
}
