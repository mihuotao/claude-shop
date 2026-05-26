package com.mall.inventory.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.mall.common.exception.BaseException;
import com.mall.common.result.ResultCode;
import com.mall.inventory.dto.AdminStockCreateRequest;
import com.mall.inventory.dto.AdminStockUpdateRequest;
import com.mall.inventory.entity.InvStock;
import com.mall.inventory.entity.InvStockLog;
import com.mall.product.feign.ProductFeignClient;
import com.mall.inventory.mapper.InvStockLogMapper;
import com.mall.inventory.mapper.InvStockMapper;
import com.mall.inventory.service.StockService;
import com.mall.product.entity.PmsSku;
import cn.hutool.core.util.StrUtil;
import com.mall.common.result.Result;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.concurrent.TimeUnit;

@Slf4j
@Service
@RequiredArgsConstructor
public class StockServiceImpl implements StockService {

    private final InvStockMapper stockMapper;
    private final InvStockLogMapper stockLogMapper;
    private final RedissonClient redissonClient;
    private final ProductFeignClient productFeignClient;

    private static final int MAX_RETRY = 3;

    @Override
    public InvStock getBySkuId(Long skuId) {
        InvStock stock = stockMapper.selectOne(new LambdaQueryWrapper<InvStock>()
                .eq(InvStock::getSkuId, skuId));
        if (stock == null) throw new BaseException(ResultCode.NOT_FOUND, "库存记录不存在");
        return stock;
    }

    @Override
    public boolean checkStock(Long skuId, Integer quantity) {
        InvStock stock = getBySkuId(skuId);
        return stock.getAvailableStock() >= quantity;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean lockStock(Long skuId, Integer quantity, Long orderId, String xid) {
        String lockKey = "stock:lock:" + skuId;
        RLock lock = redissonClient.getLock(lockKey);
        try {
            if (lock.tryLock(3, 10, TimeUnit.SECONDS)) {
                try {
                    InvStock stock = getBySkuId(skuId);
                    if (stock.getAvailableStock() < quantity) {
                        throw new BaseException(ResultCode.FAIL, "库存不足");
                    }

                    int rows = stockMapper.lockStock(skuId, quantity, stock.getVersion());
                    if (rows == 0) {
                        if (MAX_RETRY > 0) {
                            return lockStockWithRetry(skuId, quantity, orderId, xid, MAX_RETRY);
                        }
                        throw new BaseException(ResultCode.FAIL, "库存锁定失败，请重试");
                    }

                    saveStockLog(skuId, orderId, 3, quantity, stock.getAvailableStock(),
                            stock.getAvailableStock() - quantity, "订单锁定库存");
                    return true;
                } finally {
                    lock.unlock();
                }
            }
            throw new BaseException(ResultCode.FAIL, "系统繁忙，请重试");
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new BaseException(ResultCode.FAIL, "库存锁定被中断");
        }
    }

    private boolean lockStockWithRetry(Long skuId, Integer quantity, Long orderId, String xid, int retry) {
        for (int i = 0; i < retry; i++) {
            try {
                Thread.sleep(50L * (i + 1));
                InvStock stock = getBySkuId(skuId);
                if (stock.getAvailableStock() < quantity) {
                    throw new BaseException(ResultCode.FAIL, "库存不足");
                }
                int rows = stockMapper.lockStock(skuId, quantity, stock.getVersion());
                if (rows > 0) {
                    saveStockLog(skuId, orderId, 3, quantity, stock.getAvailableStock(),
                            stock.getAvailableStock() - quantity, "订单锁定库存(重试)");
                    return true;
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                throw new BaseException(ResultCode.FAIL, "库存锁定被中断");
            }
        }
        throw new BaseException(ResultCode.FAIL, "库存锁定失败，已重试" + retry + "次");
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean releaseStock(Long skuId, Integer quantity, Long orderId) {
        InvStock stock = getBySkuId(skuId);
        int rows = stockMapper.releaseLockedStock(skuId, quantity, stock.getVersion());
        if (rows > 0) {
            saveStockLog(skuId, orderId, 4, quantity, stock.getLockedStock(),
                    stock.getLockedStock() - quantity, "释放锁定库存");
            return true;
        }
        return false;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean confirmStock(Long skuId, Integer quantity, Long orderId) {
        InvStock stock = getBySkuId(skuId);
        int rows = stockMapper.confirmStock(skuId, quantity, stock.getVersion());
        if (rows > 0) {
            saveStockLog(skuId, orderId, 2, quantity, stock.getLockedStock(),
                    stock.getLockedStock() - quantity, "确认扣减库存");
            return true;
        }
        return false;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean deductStock(Long skuId, Integer quantity, Long orderId) {
        String lockKey = "stock:lock:" + skuId;
        RLock lock = redissonClient.getLock(lockKey);
        try {
            if (lock.tryLock(3, 10, TimeUnit.SECONDS)) {
                try {
                    InvStock stock = getBySkuId(skuId);
                    if (stock.getAvailableStock() < quantity) {
                        throw new BaseException(ResultCode.FAIL, "库存不足");
                    }
                    int rows = stockMapper.lockStock(skuId, quantity, stock.getVersion());
                    if (rows > 0) {
                        saveStockLog(skuId, orderId, 2, quantity, stock.getAvailableStock(),
                                stock.getAvailableStock() - quantity, "直接扣减库存");
                        return confirmStock(skuId, quantity, orderId);
                    }
                    return false;
                } finally {
                    lock.unlock();
                }
            }
            return false;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return false;
        }
    }

    @Override
    public Page<InvStock> adminPage(int pageNum, int pageSize, String keyword) {
        LambdaQueryWrapper<InvStock> wrapper = new LambdaQueryWrapper<>();
        if (StrUtil.isNotBlank(keyword)) {
            if (StrUtil.isNumeric(keyword)) {
                wrapper.and(w -> w.like(InvStock::getSkuCode, keyword)
                        .or().eq(InvStock::getSkuId, Long.parseLong(keyword)));
            } else {
                wrapper.like(InvStock::getSkuCode, keyword);
            }
        }
        wrapper.orderByDesc(InvStock::getUpdateTime);
        return stockMapper.selectPage(new Page<>(pageNum, pageSize), wrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public InvStock adminCreate(AdminStockCreateRequest request) {
        if (request.getSkuId() == null) {
            throw new BaseException(ResultCode.PARAM_MISSING, "缺少 SKU Id");
        }
        InvStock exist = stockMapper.selectOne(new LambdaQueryWrapper<InvStock>()
                .eq(InvStock::getSkuId, request.getSkuId()));
        if (exist != null) {
            throw new BaseException(ResultCode.FAIL, "库存记录已存在");
        }

        Result<PmsSku> skuResult = productFeignClient.getSkuById(request.getSkuId());
        if (skuResult == null || !skuResult.isSuccess() || skuResult.getData() == null) {
            throw new BaseException(ResultCode.PRODUCT_NOT_FOUND, "SKU 不存在");
        }
        PmsSku sku = skuResult.getData();

        InvStock stock = new InvStock();
        stock.setSkuId(sku.getId());
        stock.setSkuCode(sku.getSkuCode());
        stock.setWarehouseId(request.getWarehouseId() == null ? 1L : request.getWarehouseId());
        int totalStock = request.getTotalStock() == null ? 0 : request.getTotalStock();
        stock.setTotalStock(totalStock);
        stock.setAvailableStock(totalStock);
        stock.setLockedStock(0);
        stock.setFrozenStock(0);
        stock.setMinStock(request.getMinStock() == null ? 0 : request.getMinStock());
        stockMapper.insert(stock);
        return stock;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean adminUpdate(Long id, AdminStockUpdateRequest request) {
        InvStock stock = stockMapper.selectById(id);
        if (stock == null) throw new BaseException(ResultCode.NOT_FOUND, "库存记录不存在");

        if (request.getTotalStock() != null) {
            int newTotal = request.getTotalStock();
            int delta = newTotal - stock.getTotalStock();
            int newAvailable = stock.getAvailableStock() + delta;
            if (newAvailable < 0) {
                throw new BaseException(ResultCode.FAIL, "可用库存不足，无法降低总库存");
            }
            stock.setTotalStock(newTotal);
            stock.setAvailableStock(newAvailable);
        }
        if (request.getMinStock() != null) {
            stock.setMinStock(request.getMinStock());
        }
        if (request.getWarehouseId() != null) {
            stock.setWarehouseId(request.getWarehouseId());
        }
        return stockMapper.updateById(stock) > 0;
    }

    @Override
    public boolean adminDelete(Long id) {
        return stockMapper.deleteById(id) > 0;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean adjustStock(Long id, Integer delta) {
        if (delta == null || delta == 0) {
            return true;
        }
        InvStock stock = stockMapper.selectById(id);
        if (stock == null) throw new BaseException(ResultCode.NOT_FOUND, "库存记录不存在");
        if (stock.getAvailableStock() + delta < 0 || stock.getTotalStock() + delta < 0) {
            throw new BaseException(ResultCode.FAIL, "可用库存不足，无法扣减");
        }
        int rows = stockMapper.adjustStockById(id, delta, stock.getVersion());
        if (rows == 0) {
            throw new BaseException(ResultCode.FAIL, "库存调整失败，请重试");
        }
        return true;
    }

    private void saveStockLog(Long skuId, Long orderId, Integer changeType, Integer quantity,
                               Integer before, Integer after, String remark) {
        InvStockLog logEntry = new InvStockLog();
        logEntry.setSkuId(skuId);
        logEntry.setOrderId(orderId);
        logEntry.setChangeType(changeType);
        logEntry.setChangeQuantity(quantity);
        logEntry.setBeforeStock(before);
        logEntry.setAfterStock(after);
        logEntry.setRemark(remark);
        stockLogMapper.insert(logEntry);
    }
}
