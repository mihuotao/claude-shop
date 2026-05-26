package com.mall.payment.service;

import com.mall.payment.entity.PayRecord;

import java.math.BigDecimal;

public interface PaymentService {
    String createPayment(Long orderId, String orderNo, Long memberId, BigDecimal amount, Integer payType);
    void handleCallback(String payNo, String tradeNo, String callbackData);
    PayRecord getByPayNo(String payNo);
    PayRecord getByOrderNo(String orderNo);
    void pay(String payNo);
    String refund(String orderNo, String reason);
}
