package com.mall.order.service.impl;

import cn.hutool.core.util.IdUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.mall.common.context.RequestContext;
import com.mall.common.exception.BaseException;
import com.mall.common.result.Result;
import com.mall.common.result.ResultCode;
import com.mall.inventory.feign.InventoryFeignClient;
import com.mall.order.dto.OrderCreateRequest;
import com.mall.order.dto.OrderCreateRequest.OrderItemRequest;
import com.mall.order.dto.OrderResponse;
import com.mall.order.entity.OmsOrder;
import com.mall.order.entity.OmsOrderItem;
import com.mall.order.entity.OmsOrderLog;
import com.mall.order.mapper.OmsOrderItemMapper;
import com.mall.order.mapper.OmsOrderLogMapper;
import com.mall.order.mapper.OmsOrderMapper;
import com.mall.order.service.OrderService;
import com.mall.product.feign.ProductFeignClient;
import com.mall.product.entity.PmsSku;
import com.mall.user.entity.UmsAddress;
import com.mall.user.feign.MemberFeignClient;
import io.seata.spring.annotation.GlobalTransactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class OrderServiceImpl extends ServiceImpl<OmsOrderMapper, OmsOrder> implements OrderService {

    private final OmsOrderMapper orderMapper;
    private final OmsOrderItemMapper orderItemMapper;
    private final OmsOrderLogMapper orderLogMapper;
    private final InventoryFeignClient inventoryFeignClient;
    private final ProductFeignClient productFeignClient;
    private final MemberFeignClient memberFeignClient;
    private final RabbitTemplate rabbitTemplate;

    @Override
    @GlobalTransactional(name = "create_order", rollbackFor = Exception.class)
    @Transactional(rollbackFor = Exception.class)
    public String createOrder(OrderCreateRequest request, Long memberId) {
        String orderNo = generateOrderNo();

        // 1. 计算商品总金额 + 锁定库存
        BigDecimal totalAmount = BigDecimal.ZERO;
        List<OmsOrderItem> orderItems = new ArrayList<>();

        for (OrderItemRequest item : request.getItems()) {
            Result<PmsSku> skuResult = productFeignClient.getSkuById(item.getSkuId());
            if (!skuResult.isSuccess() || skuResult.getData() == null) {
                throw new BaseException(ResultCode.NOT_FOUND, "SKU不存在: " + item.getSkuId());
            }
            PmsSku sku = skuResult.getData();

            // 锁定库存（通过 Feign 调用 inventory 服务）
            Result<Boolean> lockResult = inventoryFeignClient.lockStock(
                    item.getSkuId(), item.getQuantity(), 0L, null);
            if (!lockResult.isSuccess() || !Boolean.TRUE.equals(lockResult.getData())) {
                throw new BaseException(ResultCode.FAIL, "库存不足: " + sku.getSkuName());
            }

            OmsOrderItem orderItem = new OmsOrderItem();
            orderItem.setOrderNo(orderNo);
            orderItem.setSkuId(sku.getId());
            orderItem.setSkuCode(sku.getSkuCode());
            orderItem.setSkuName(sku.getSkuName());
            orderItem.setSkuSpecs(sku.getSpecs());
            orderItem.setProductImage(sku.getMainImage());
            orderItem.setUnitPrice(sku.getPrice());
            orderItem.setQuantity(item.getQuantity());
            BigDecimal itemTotal = sku.getPrice().multiply(BigDecimal.valueOf(item.getQuantity()));
            orderItem.setTotalPrice(itemTotal);
            orderItems.add(orderItem);

            totalAmount = totalAmount.add(itemTotal);
        }

        // 2. 构建订单
        OmsOrder order = new OmsOrder();
        order.setOrderNo(orderNo);
        order.setMemberId(memberId);
        order.setTotalAmount(totalAmount);
        order.setShippingFee(BigDecimal.ZERO);
        order.setCouponDiscount(BigDecimal.ZERO);
        order.setPromotionDiscount(BigDecimal.ZERO);
        order.setPayableAmount(totalAmount);
        order.setPayType(request.getPayType() != null ? request.getPayType() : 0);
        order.setSourceType(request.getSourceType());
        order.setOrderStatus(1); // 待支付

        // 3. 收货地址快照
        if (request.getAddressId() != null) {
            Result<UmsAddress> addrResult = memberFeignClient.getAddressById(request.getAddressId());
            // Using address directly if available, simplified here
            order.setReceiverName("");
            order.setReceiverPhone("");
            order.setReceiverProvince("");
            order.setReceiverCity("");
            order.setReceiverDistrict("");
            order.setReceiverDetail("");
        }
        order.setRemark(request.getRemark());
        orderMapper.insert(order);

        // 4. 保存订单项（更新 orderId）
        for (OmsOrderItem item : orderItems) {
            item.setOrderId(order.getId());
            orderItemMapper.insert(item);
        }

        // 5. 记录日志
        saveOrderLog(order.getId(), orderNo, null, 1, "创建订单");

        // 6. 发送延时消息（30分钟后未支付自动取消）
        rabbitTemplate.convertAndSend("mall.order.exchange", "order.create", orderNo);

        log.info("订单创建成功: orderNo={}, amount={}", orderNo, totalAmount);
        return orderNo;
    }

    @Override
    public OrderResponse getOrderDetail(Long orderId) {
        OmsOrder order = orderMapper.selectById(orderId);
        if (order == null) throw new BaseException(ResultCode.NOT_FOUND, "订单不存在");

        List<OmsOrderItem> items = orderItemMapper.selectList(
                new LambdaQueryWrapper<OmsOrderItem>().eq(OmsOrderItem::getOrderId, orderId));

        OrderResponse resp = new OrderResponse();
        resp.setOrder(order);
        resp.setItems(items);
        return resp;
    }

    @Override
    @GlobalTransactional(name = "cancel_order", rollbackFor = Exception.class)
    @Transactional(rollbackFor = Exception.class)
    public void cancelOrder(Long orderId, String reason) {
        OmsOrder order = orderMapper.selectById(orderId);
        if (order == null) throw new BaseException(ResultCode.NOT_FOUND, "订单不存在");
        if (order.getOrderStatus() != 1) throw new BaseException(ResultCode.FAIL, "当前状态不可取消");

        Integer fromStatus = order.getOrderStatus();
        order.setOrderStatus(5);
        order.setCancelTime(LocalDateTime.now());
        order.setCancelReason(reason);
        orderMapper.updateById(order);

        // 释放库存
        List<OmsOrderItem> items = orderItemMapper.selectList(
                new LambdaQueryWrapper<OmsOrderItem>().eq(OmsOrderItem::getOrderId, orderId));
        for (OmsOrderItem item : items) {
            inventoryFeignClient.releaseStock(item.getSkuId(), item.getQuantity(), orderId);
        }

        saveOrderLog(orderId, order.getOrderNo(), fromStatus, 5, "取消订单: " + reason);
        rabbitTemplate.convertAndSend("mall.order.exchange", "order.cancel", order.getOrderNo());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void paySuccess(Long orderId) {
        OmsOrder order = orderMapper.selectById(orderId);
        if (order == null) throw new BaseException(ResultCode.NOT_FOUND, "订单不存在");

        Integer fromStatus = order.getOrderStatus();
        order.setOrderStatus(2);
        order.setPaymentTime(LocalDateTime.now());
        orderMapper.updateById(order);

        // 确认扣减库存
        List<OmsOrderItem> items = orderItemMapper.selectList(
                new LambdaQueryWrapper<OmsOrderItem>().eq(OmsOrderItem::getOrderId, orderId));
        for (OmsOrderItem item : items) {
            inventoryFeignClient.confirmStock(item.getSkuId(), item.getQuantity(), orderId);
        }

        saveOrderLog(orderId, order.getOrderNo(), fromStatus, 2, "支付成功");
        rabbitTemplate.convertAndSend("mall.order.exchange", "order.pay", order.getOrderNo());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deliverOrder(Long orderId) {
        OmsOrder order = orderMapper.selectById(orderId);
        if (order == null || order.getOrderStatus() != 2) {
            throw new BaseException(ResultCode.FAIL, "当前状态不可发货");
        }
        Integer fromStatus = order.getOrderStatus();
        order.setOrderStatus(3);
        order.setDeliveryTime(LocalDateTime.now());
        orderMapper.updateById(order);
        saveOrderLog(orderId, order.getOrderNo(), fromStatus, 3, "订单发货");
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void confirmReceive(Long orderId) {
        OmsOrder order = orderMapper.selectById(orderId);
        if (order == null || order.getOrderStatus() != 3) {
            throw new BaseException(ResultCode.FAIL, "当前状态不可确认收货");
        }
        Integer fromStatus = order.getOrderStatus();
        order.setOrderStatus(4);
        order.setReceiveTime(LocalDateTime.now());
        orderMapper.updateById(order);
        saveOrderLog(orderId, order.getOrderNo(), fromStatus, 4, "确认收货");
    }

    @Override
    public Page<OmsOrder> pageByMember(Long memberId, int pageNum, int pageSize) {
        return orderMapper.selectPage(new Page<>(pageNum, pageSize),
                new LambdaQueryWrapper<OmsOrder>()
                        .eq(OmsOrder::getMemberId, memberId)
                        .orderByDesc(OmsOrder::getCreateTime));
    }

    private String generateOrderNo() {
        return "ORD" + IdUtil.getSnowflakeNextIdStr();
    }

    private void saveOrderLog(Long orderId, String orderNo, Integer fromStatus, Integer toStatus, String remark) {
        OmsOrderLog logEntry = new OmsOrderLog();
        logEntry.setOrderId(orderId);
        logEntry.setOrderNo(orderNo);
        logEntry.setOperator(RequestContext.getUsername());
        logEntry.setFromStatus(fromStatus);
        logEntry.setToStatus(toStatus);
        logEntry.setRemark(remark);
        orderLogMapper.insert(logEntry);
    }
}
