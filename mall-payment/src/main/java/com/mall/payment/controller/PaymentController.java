package com.mall.payment.controller;

import com.mall.common.result.Result;
import com.mall.payment.entity.PayRecord;
import com.mall.payment.service.PaymentService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;

@RestController
@RequestMapping("/payment")
@RequiredArgsConstructor
public class PaymentController {

    private final PaymentService paymentService;

    @PostMapping("/create")
    public Result<String> create(@RequestParam Long orderId,
                                  @RequestParam String orderNo,
                                  @RequestParam Long memberId,
                                  @RequestParam BigDecimal amount,
                                  @RequestParam Integer payType) {
        return Result.ok(paymentService.createPayment(orderId, orderNo, memberId, amount, payType));
    }

    @PostMapping("/callback")
    public Result<Void> callback(@RequestParam String payNo,
                                  @RequestParam String tradeNo,
                                  @RequestParam(required = false) String callbackData) {
        paymentService.handleCallback(payNo, tradeNo, callbackData);
        return Result.ok();
    }

    @GetMapping("/{payNo}")
    public Result<PayRecord> getByPayNo(@PathVariable String payNo) {
        return Result.ok(paymentService.getByPayNo(payNo));
    }

    @GetMapping("/order/{orderNo}")
    public Result<PayRecord> getByOrderNo(@PathVariable String orderNo) {
        return Result.ok(paymentService.getByOrderNo(orderNo));
    }

    @PostMapping("/refund")
    public Result<String> refund(@RequestParam String orderNo,
                                  @RequestParam String reason) {
        return Result.ok(paymentService.refund(orderNo, reason));
    }

    @PostMapping("/pay/{payNo}")
    public Result<Void> pay(@PathVariable String payNo) {
        paymentService.pay(payNo);
        return Result.ok();
    }
}
