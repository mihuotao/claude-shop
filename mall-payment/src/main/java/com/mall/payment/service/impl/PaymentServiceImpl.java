package com.mall.payment.service.impl;

import cn.hutool.core.util.IdUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.mall.common.exception.BaseException;
import com.mall.common.result.ResultCode;
import com.mall.order.feign.OrderFeignClient;
import com.mall.payment.entity.PayIdempotent;
import com.mall.payment.entity.PayRecord;
import com.mall.payment.entity.PayRefund;
import com.mall.payment.mapper.PayIdempotentMapper;
import com.mall.payment.mapper.PayRecordMapper;
import com.mall.payment.mapper.PayRefundMapper;
import com.mall.payment.service.PaymentService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Slf4j
@Service
@RequiredArgsConstructor
public class PaymentServiceImpl implements PaymentService {

    private final PayRecordMapper payRecordMapper;
    private final PayRefundMapper payRefundMapper;
    private final PayIdempotentMapper idempotentMapper;
    private final RabbitTemplate rabbitTemplate;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public String createPayment(Long orderId, String orderNo, Long memberId, BigDecimal amount, Integer payType) {
        PayRecord exist = payRecordMapper.selectOne(new LambdaQueryWrapper<PayRecord>()
                .eq(PayRecord::getOrderNo, orderNo));
        if (exist != null) {
            return exist.getPayNo();
        }

        String payNo = "PAY" + IdUtil.getSnowflakeNextIdStr();
        PayRecord record = new PayRecord();
        record.setPayNo(payNo);
        record.setOrderNo(orderNo);
        record.setOrderId(orderId);
        record.setMemberId(memberId);
        record.setPayAmount(amount);
        record.setPayType(payType);
        record.setPayStatus(0); // 待支付
        payRecordMapper.insert(record);

        log.info("创建支付单: payNo={}, orderNo={}, amount={}", payNo, orderNo, amount);
        return payNo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void handleCallback(String payNo, String tradeNo, String callbackData) {
        // 幂等检查
        String idempotentKey = "pay_callback:" + tradeNo;
        PayIdempotent exist = idempotentMapper.selectOne(new LambdaQueryWrapper<PayIdempotent>()
                .eq(PayIdempotent::getIdempotentKey, idempotentKey));
        if (exist != null && exist.getStatus() == 1) {
            log.info("重复回调已忽略: tradeNo={}", tradeNo);
            return;
        }

        PayRecord record = payRecordMapper.selectOne(new LambdaQueryWrapper<PayRecord>()
                .eq(PayRecord::getPayNo, payNo));
        if (record == null) throw new BaseException(ResultCode.NOT_FOUND, "支付记录不存在");

        record.setPayStatus(1); // 支付成功
        record.setTradeNo(tradeNo);
        record.setCallbackData(callbackData);
        record.setCallbackTime(LocalDateTime.now());
        payRecordMapper.updateById(record);

        // 幂等记录
        PayIdempotent idempotent = new PayIdempotent();
        idempotent.setIdempotentKey(idempotentKey);
        idempotent.setBizType("PAY");
        idempotent.setStatus(1);
        idempotentMapper.insert(idempotent);

        // 通知订单服务
        rabbitTemplate.convertAndSend("mall.order.exchange", "order.pay", record.getOrderNo());

        log.info("支付回调处理成功: payNo={}, tradeNo={}", payNo, tradeNo);
    }

    @Override
    public PayRecord getByPayNo(String payNo) {
        return payRecordMapper.selectOne(new LambdaQueryWrapper<PayRecord>()
                .eq(PayRecord::getPayNo, payNo));
    }

    @Override
    public PayRecord getByOrderNo(String orderNo) {
        return payRecordMapper.selectOne(new LambdaQueryWrapper<PayRecord>()
                .eq(PayRecord::getOrderNo, orderNo));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void pay(String payNo) {
        PayRecord record = payRecordMapper.selectOne(new LambdaQueryWrapper<PayRecord>()
                .eq(PayRecord::getPayNo, payNo));
        if (record == null) throw new BaseException(ResultCode.NOT_FOUND, "支付记录不存在");
        if (record.getPayStatus() != 0) throw new BaseException(ResultCode.FAIL, "当前状态不可支付");

        String tradeNo = "SIM" + IdUtil.getSnowflakeNextIdStr();
        record.setPayStatus(1);
        record.setTradeNo(tradeNo);
        record.setCallbackTime(LocalDateTime.now());
        payRecordMapper.updateById(record);

        rabbitTemplate.convertAndSend("mall.order.exchange", "order.pay", record.getOrderNo());
        log.info("模拟支付成功: payNo={}, tradeNo={}", payNo, tradeNo);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public String refund(String orderNo, String reason) {
        PayRecord record = getByOrderNo(orderNo);
        if (record == null) throw new BaseException(ResultCode.NOT_FOUND, "支付记录不存在");
        if (record.getPayStatus() != 1) throw new BaseException(ResultCode.FAIL, "当前状态不可退款");

        String refundNo = "REF" + IdUtil.getSnowflakeNextIdStr();
        PayRefund refund = new PayRefund();
        refund.setRefundNo(refundNo);
        refund.setPayNo(record.getPayNo());
        refund.setOrderNo(orderNo);
        refund.setMemberId(record.getMemberId());
        refund.setRefundAmount(record.getPayAmount());
        refund.setRefundReason(reason);
        refund.setRefundStatus(0); // 退款中
        payRefundMapper.insert(refund);

        record.setPayStatus(3); // 已退款
        record.setRefundAmount(record.getPayAmount());
        record.setRefundTime(LocalDateTime.now());
        record.setRefundReason(reason);
        payRecordMapper.updateById(record);

        log.info("创建退款单: refundNo={}, orderNo={}", refundNo, orderNo);
        return refundNo;
    }
}
