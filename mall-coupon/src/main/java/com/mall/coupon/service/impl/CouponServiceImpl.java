package com.mall.coupon.service.impl;

import cn.hutool.core.util.IdUtil;
import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.bean.copier.CopyOptions;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.mall.common.exception.BaseException;
import com.mall.common.result.ResultCode;
import com.mall.coupon.dto.AdminCouponTemplateRequest;
import com.mall.coupon.entity.CpnOrderCoupon;
import com.mall.coupon.entity.CpnTemplate;
import com.mall.coupon.entity.CpnUserCoupon;
import com.mall.coupon.mapper.CpnOrderCouponMapper;
import com.mall.coupon.mapper.CpnTemplateMapper;
import com.mall.coupon.mapper.CpnUserCouponMapper;
import com.mall.coupon.service.CouponService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.TimeUnit;

@Slf4j
@Service
@RequiredArgsConstructor
public class CouponServiceImpl implements CouponService {

    private final CpnTemplateMapper templateMapper;
    private final CpnUserCouponMapper userCouponMapper;
    private final CpnOrderCouponMapper orderCouponMapper;
    private final RedissonClient redissonClient;

    @Override
    public CpnTemplate getTemplate(Long id) {
        CpnTemplate template = templateMapper.selectById(id);
        if (template == null) throw new BaseException(ResultCode.NOT_FOUND, "优惠券模板不存在");
        return template;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public CpnUserCoupon receive(Long templateId, Long userId) {
        CpnTemplate template = getTemplate(templateId);
        if (template.getStatus() == 0) throw new BaseException(ResultCode.FAIL, "优惠券已停用");

        LocalDateTime now = LocalDateTime.now();
        if (template.getStartTime() != null && now.isBefore(template.getStartTime())) {
            throw new BaseException(ResultCode.FAIL, "优惠券未到领取时间");
        }
        if (template.getEndTime() != null && now.isAfter(template.getEndTime())) {
            throw new BaseException(ResultCode.FAIL, "优惠券已过期");
        }
        if (template.getEndTime() == null && template.getValidDays() == null) {
            throw new BaseException(ResultCode.FAIL, "优惠券有效期未配置");
        }

        String lockKey = "coupon:receive:" + templateId;
        RLock lock = redissonClient.getLock(lockKey);
        try {
            if (lock.tryLock(5, 10, TimeUnit.SECONDS)) {
                try {
                    if (template.getIssuedQuantity() >= template.getTotalQuantity()) {
                        throw new BaseException(ResultCode.FAIL, "优惠券已领完");
                    }

                    // 检查用户领取限制
                    Long userCount = userCouponMapper.selectCount(new LambdaQueryWrapper<CpnUserCoupon>()
                            .eq(CpnUserCoupon::getTemplateId, templateId)
                            .eq(CpnUserCoupon::getUserId, userId));
                    if (userCount >= template.getPerUserLimit()) {
                        throw new BaseException(ResultCode.FAIL, "已达领取上限");
                    }

                    // 发放数量+1
                    int rows = templateMapper.incrIssuedQuantity(templateId);
                    if (rows == 0) throw new BaseException(ResultCode.FAIL, "优惠券已领完");

                    // 计算抵扣金额
                    BigDecimal discountValue = template.getFaceValue();

                    // 生成用户券
                    CpnUserCoupon coupon = new CpnUserCoupon();
                    coupon.setTemplateId(templateId);
                    coupon.setUserId(userId);
                    coupon.setCouponCode("CPN" + IdUtil.getSnowflakeNextIdStr());
                    coupon.setDiscountValue(discountValue);
                    coupon.setMinSpend(template.getThreshold());
                    coupon.setStatus(0); // 未使用
                    if (template.getEndTime() != null) {
                        coupon.setExpireTime(template.getEndTime());
                    } else {
                        coupon.setExpireTime(now.plusDays(template.getValidDays()));
                    }
                    userCouponMapper.insert(coupon);

                    return coupon;
                } finally {
                    lock.unlock();
                }
            }
            throw new BaseException(ResultCode.FAIL, "系统繁忙，请稍后重试");
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new BaseException(ResultCode.FAIL, "领券被中断");
        }
    }

    @Override
    public List<CpnUserCoupon> listUserCoupons(Long userId, Integer status) {
        LambdaQueryWrapper<CpnUserCoupon> wrapper = new LambdaQueryWrapper<CpnUserCoupon>()
                .eq(CpnUserCoupon::getUserId, userId);
        if (status != null) wrapper.eq(CpnUserCoupon::getStatus, status);
        return userCouponMapper.selectList(wrapper.orderByDesc(CpnUserCoupon::getReceiveTime));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public BigDecimal useCoupon(Long userCouponId, Long orderId, String orderNo, BigDecimal orderAmount) {
        CpnUserCoupon coupon = userCouponMapper.selectById(userCouponId);
        if (coupon == null) throw new BaseException(ResultCode.NOT_FOUND, "优惠券不存在");
        if (coupon.getStatus() != 0) throw new BaseException(ResultCode.FAIL, "优惠券状态不可用");
        if (LocalDateTime.now().isAfter(coupon.getExpireTime())) {
            coupon.setStatus(3); // 过期
            userCouponMapper.updateById(coupon);
            throw new BaseException(ResultCode.FAIL, "优惠券已过期");
        }
        if (orderAmount.compareTo(coupon.getMinSpend()) < 0) {
            throw new BaseException(ResultCode.FAIL, "未达到使用门槛");
        }

        // 先锁定券
        coupon.setStatus(1); // 锁定
        coupon.setOrderId(orderId);
        coupon.setUsedTime(LocalDateTime.now());
        userCouponMapper.updateById(coupon);

        // 记录关联
        CpnOrderCoupon orderCoupon = new CpnOrderCoupon();
        orderCoupon.setOrderId(orderId);
        orderCoupon.setOrderNo(orderNo);
        orderCoupon.setUserCouponId(userCouponId);
        orderCoupon.setTemplateId(coupon.getTemplateId());
        orderCoupon.setAppliedAmount(coupon.getDiscountValue());
        orderCouponMapper.insert(orderCoupon);

        // 核销
        coupon.setStatus(2); // 已使用
        userCouponMapper.updateById(coupon);

        return coupon.getDiscountValue();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void returnCoupon(Long userCouponId) {
        CpnUserCoupon coupon = userCouponMapper.selectById(userCouponId);
        if (coupon == null || coupon.getStatus() != 2) {
            throw new BaseException(ResultCode.FAIL, "优惠券状态不支持退回");
        }

        // 逆向关联
        CpnOrderCoupon orderCoupon = orderCouponMapper.selectOne(new LambdaQueryWrapper<CpnOrderCoupon>()
                .eq(CpnOrderCoupon::getUserCouponId, userCouponId));
        if (orderCoupon != null) {
            orderCoupon.setStatus(2); // 已退回
            orderCouponMapper.updateById(orderCoupon);
        }

        coupon.setStatus(4); // 已退回
        coupon.setOrderId(null);
        coupon.setUsedTime(null);
        userCouponMapper.updateById(coupon);
    }

    @Override
    public Page<CpnTemplate> adminPage(int pageNum, int pageSize, String keyword, Integer status) {
        LambdaQueryWrapper<CpnTemplate> wrapper = new LambdaQueryWrapper<>();
        if (keyword != null && !keyword.isBlank()) {
            wrapper.like(CpnTemplate::getName, keyword);
        }
        if (status != null) {
            wrapper.eq(CpnTemplate::getStatus, status);
        }
        wrapper.orderByDesc(CpnTemplate::getCreateTime);
        return templateMapper.selectPage(new Page<>(pageNum, pageSize), wrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public CpnTemplate adminCreate(AdminCouponTemplateRequest request) {
        if (request.getEndTime() == null && request.getValidDays() == null) {
            throw new BaseException(ResultCode.PARAM_MISSING, "有效期未配置");
        }
        if (request.getStartTime() != null && request.getEndTime() != null
                && request.getEndTime().isBefore(request.getStartTime())) {
            throw new BaseException(ResultCode.PARAM_ERROR, "结束时间不能早于开始时间");
        }
        CpnTemplate template = new CpnTemplate();
        BeanUtil.copyProperties(request, template, CopyOptions.create().ignoreNullValue());
        template.setIssuedQuantity(0);
        if (template.getStatus() == null) {
            template.setStatus(1);
        }
        templateMapper.insert(template);
        return template;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean adminUpdate(Long id, AdminCouponTemplateRequest request) {
        CpnTemplate template = templateMapper.selectById(id);
        if (template == null) throw new BaseException(ResultCode.NOT_FOUND, "优惠券模板不存在");
        if (request.getEndTime() == null && request.getValidDays() == null
                && template.getEndTime() == null && template.getValidDays() == null) {
            throw new BaseException(ResultCode.PARAM_MISSING, "有效期未配置");
        }
        if (request.getStartTime() != null && request.getEndTime() != null
                && request.getEndTime().isBefore(request.getStartTime())) {
            throw new BaseException(ResultCode.PARAM_ERROR, "结束时间不能早于开始时间");
        }
        BeanUtil.copyProperties(request, template, CopyOptions.create().ignoreNullValue());
        return templateMapper.updateById(template) > 0;
    }

    @Override
    public boolean adminDelete(Long id) {
        return templateMapper.deleteById(id) > 0;
    }
}
