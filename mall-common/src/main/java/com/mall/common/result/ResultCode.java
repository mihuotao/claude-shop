package com.mall.common.result;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 统一状态码枚举
 */
@Getter
@AllArgsConstructor
public enum ResultCode {

    SUCCESS(200, "操作成功"),
    FAIL(500, "操作失败"),

    // 参数校验 400
    PARAM_ERROR(400, "参数错误"),
    PARAM_MISSING(4001, "缺少必要参数"),
    PARAM_TYPE_ERROR(4002, "参数类型错误"),

    // 认证授权 401
    UNAUTHORIZED(401, "未登录或 token 已过期"),
    FORBIDDEN(403, "无访问权限"),

    // 数据 404
    NOT_FOUND(404, "数据不存在"),

    // 业务异常 500
    BUSINESS_ERROR(5001, "业务处理异常"),

    // 商品
    PRODUCT_NOT_FOUND(5101, "商品不存在"),
    PRODUCT_OFF_SHELF(5102, "商品已下架"),

    // 库存
    STOCK_INSUFFICIENT(5201, "库存不足"),
    STOCK_LOCK_FAILED(5202, "库存锁定失败"),

    // 秒杀
    SECKILL_NOT_START(5301, "秒杀未开始"),
    SECKILL_ENDED(5302, "秒杀已结束"),
    SECKILL_ALREADY_BOUGHT(5303, "已经参与过本次秒杀"),
    SECKILL_SOLD_OUT(5304, "秒杀商品已售罄"),

    // 订单
    ORDER_NOT_FOUND(5401, "订单不存在"),
    ORDER_STATUS_ERROR(5402, "订单状态异常"),
    ORDER_CANNOT_CANCEL(5403, "订单不可取消"),

    // 支付
    PAY_FAILED(5501, "支付失败"),
    PAY_AMOUNT_MISMATCH(5502, "支付金额不匹配"),

    // 优惠券
    COUPON_NOT_FOUND(5601, "优惠券不存在"),
    COUPON_EXPIRED(5602, "优惠券已过期"),
    COUPON_USED(5603, "优惠券已使用"),

    // 限流
    RATE_LIMITED(429, "请求过于频繁，请稍后再试"),

    // 系统
    SYSTEM_ERROR(9999, "系统繁忙，请稍后再试");

    private final int code;
    private final String message;
}
