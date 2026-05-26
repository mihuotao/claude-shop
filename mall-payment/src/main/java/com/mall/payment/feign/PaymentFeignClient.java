package com.mall.payment.feign;

import com.mall.common.result.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;

@FeignClient(name = "mall-payment", path = "/payment")
public interface PaymentFeignClient {

    @PostMapping("/create")
    Result<String> createPayment(@RequestParam("orderId") Long orderId,
                                  @RequestParam("orderNo") String orderNo,
                                  @RequestParam("memberId") Long memberId,
                                  @RequestParam("amount") BigDecimal amount,
                                  @RequestParam("payType") Integer payType);

    @GetMapping("/{payNo}")
    Result<?> getByPayNo(@PathVariable("payNo") String payNo);

    @PostMapping("/refund")
    Result<String> refund(@RequestParam("orderNo") String orderNo, @RequestParam("reason") String reason);
}
