package com.mall.seckill.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.mall.common.exception.BaseException;
import com.mall.common.result.Result;
import com.mall.common.result.ResultCode;
import com.mall.product.entity.PmsSku;
import com.mall.product.entity.PmsSpu;
import com.mall.product.feign.ProductFeignClient;
import com.mall.seckill.dto.AdminSeckillDto;
import com.mall.seckill.dto.AdminSeckillRequest;
import com.mall.seckill.entity.SkActivity;
import com.mall.seckill.entity.SkItem;
import com.mall.seckill.mapper.SkActivityMapper;
import com.mall.seckill.mapper.SkItemMapper;
import com.mall.seckill.service.AdminSeckillService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AdminSeckillServiceImpl implements AdminSeckillService {

    private final SkActivityMapper activityMapper;
    private final SkItemMapper itemMapper;
    private final ProductFeignClient productFeignClient;

    @Override
    public Page<AdminSeckillDto> page(int pageNum, int pageSize, String keyword) {
        LambdaQueryWrapper<SkActivity> wrapper = new LambdaQueryWrapper<>();
        if (keyword != null && !keyword.isBlank()) {
            wrapper.like(SkActivity::getName, keyword);
        }
        wrapper.orderByDesc(SkActivity::getCreateTime);
        Page<SkActivity> page = activityMapper.selectPage(new Page<>(pageNum, pageSize), wrapper);

        List<Long> activityIds = page.getRecords().stream().map(SkActivity::getId).toList();
        Map<Long, SkItem> itemMap = activityIds.isEmpty() ? Map.of() :
                itemMapper.selectList(new LambdaQueryWrapper<SkItem>().in(SkItem::getActivityId, activityIds))
                        .stream()
                        .collect(Collectors.toMap(SkItem::getActivityId, item -> item, (a, b) -> a));

        List<AdminSeckillDto> records = page.getRecords().stream()
                .map(activity -> toDto(activity, itemMap.get(activity.getId())))
                .collect(Collectors.toList());

        Page<AdminSeckillDto> result = new Page<>(page.getCurrent(), page.getSize(), page.getTotal());
        result.setRecords(records);
        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public AdminSeckillDto create(AdminSeckillRequest request) {
        validateRequest(request);
        PmsSku sku = loadSku(request.getSkuId(), request.getSpuId());

        SkActivity activity = new SkActivity();
        activity.setName(request.getName());
        activity.setStartTime(request.getStartTime());
        activity.setEndTime(request.getEndTime());
        activity.setStatus(resolveStatus(request.getStartTime(), request.getEndTime()));
        activityMapper.insert(activity);

        SkItem item = new SkItem();
        item.setActivityId(activity.getId());
        item.setSkuId(sku.getId());
        item.setSkuCode(sku.getSkuCode());
        item.setSkuName(sku.getSkuName());
        item.setSeckillPrice(request.getSeckillPrice());
        item.setSeckillStock(request.getStock());
        item.setLimitPerUser(request.getLimitPerUser());
        item.setStatus(1);
        itemMapper.insert(item);

        return toDto(activity, item);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean update(Long id, AdminSeckillRequest request) {
        SkActivity activity = activityMapper.selectById(id);
        if (activity == null) throw new BaseException(ResultCode.NOT_FOUND, "秒杀活动不存在");

        SkItem item = itemMapper.selectOne(new LambdaQueryWrapper<SkItem>()
                .eq(SkItem::getActivityId, id));
        if (item == null) throw new BaseException(ResultCode.NOT_FOUND, "秒杀商品不存在");

        if (request.getSkuId() != null && !Objects.equals(request.getSkuId(), item.getSkuId())) {
            PmsSku sku = loadSku(request.getSkuId(), request.getSpuId());
            item.setSkuId(sku.getId());
            item.setSkuCode(sku.getSkuCode());
            item.setSkuName(sku.getSkuName());
        } else if (request.getSpuId() != null) {
            loadSku(item.getSkuId(), request.getSpuId());
        }

        if (request.getName() != null) activity.setName(request.getName());
        if (request.getStartTime() != null) activity.setStartTime(request.getStartTime());
        if (request.getEndTime() != null) activity.setEndTime(request.getEndTime());
        if (activity.getStartTime() != null && activity.getEndTime() != null) {
            activity.setStatus(resolveStatus(activity.getStartTime(), activity.getEndTime()));
        }

        if (request.getSeckillPrice() != null) item.setSeckillPrice(request.getSeckillPrice());
        if (request.getStock() != null) item.setSeckillStock(request.getStock());
        if (request.getLimitPerUser() != null) item.setLimitPerUser(request.getLimitPerUser());

        activityMapper.updateById(activity);
        return itemMapper.updateById(item) > 0;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean delete(Long id) {
        itemMapper.delete(new LambdaQueryWrapper<SkItem>().eq(SkItem::getActivityId, id));
        return activityMapper.deleteById(id) > 0;
    }

    private void validateRequest(AdminSeckillRequest request) {
        if (request.getName() == null || request.getName().isBlank()) {
            throw new BaseException(ResultCode.PARAM_ERROR, "活动名称不能为空");
        }
        if (request.getSkuId() == null) {
            throw new BaseException(ResultCode.PARAM_MISSING, "缺少 SKU Id");
        }
        if (request.getStartTime() == null || request.getEndTime() == null) {
            throw new BaseException(ResultCode.PARAM_MISSING, "秒杀时间不能为空");
        }
        if (request.getEndTime().isBefore(request.getStartTime())) {
            throw new BaseException(ResultCode.PARAM_ERROR, "结束时间不能早于开始时间");
        }
        if (request.getSeckillPrice() == null) {
            throw new BaseException(ResultCode.PARAM_MISSING, "秒杀价格不能为空");
        }
        if (request.getStock() == null || request.getStock() <= 0) {
            throw new BaseException(ResultCode.PARAM_ERROR, "秒杀库存必须大于 0");
        }
        if (request.getLimitPerUser() == null || request.getLimitPerUser() <= 0) {
            request.setLimitPerUser(1);
        }
    }

    private PmsSku loadSku(Long skuId, Long expectedSpuId) {
        Result<PmsSku> skuResult = productFeignClient.getSkuById(skuId);
        if (skuResult == null || !skuResult.isSuccess() || skuResult.getData() == null) {
            throw new BaseException(ResultCode.PRODUCT_NOT_FOUND, "SKU 不存在");
        }
        PmsSku sku = skuResult.getData();
        if (expectedSpuId != null && !Objects.equals(expectedSpuId, sku.getSpuId())) {
            throw new BaseException(ResultCode.PARAM_ERROR, "SPU 与 SKU 不匹配");
        }
        return sku;
    }

    private AdminSeckillDto toDto(SkActivity activity, SkItem item) {
        AdminSeckillDto dto = new AdminSeckillDto();
        dto.setId(activity.getId());
        dto.setName(activity.getName());
        dto.setStartTime(activity.getStartTime());
        dto.setEndTime(activity.getEndTime());
        dto.setStatus(resolveStatus(activity.getStartTime(), activity.getEndTime()));

        if (item != null) {
            dto.setSkuId(item.getSkuId());
            dto.setSeckillPrice(item.getSeckillPrice());
            dto.setStock(item.getSeckillStock());
            dto.setLimitPerUser(item.getLimitPerUser());

            Result<PmsSku> skuResult = productFeignClient.getSkuById(item.getSkuId());
            if (skuResult != null && skuResult.isSuccess() && skuResult.getData() != null) {
                PmsSku sku = skuResult.getData();
                dto.setSpuId(sku.getSpuId());
                Result<PmsSpu> spuResult = productFeignClient.getSpuById(sku.getSpuId());
                if (spuResult != null && spuResult.isSuccess() && spuResult.getData() != null) {
                    dto.setSpuName(spuResult.getData().getSpuName());
                }
            }
        }
        return dto;
    }

    private int resolveStatus(LocalDateTime startTime, LocalDateTime endTime) {
        LocalDateTime now = LocalDateTime.now();
        if (now.isBefore(startTime)) return 0;
        if (now.isAfter(endTime)) return 2;
        return 1;
    }
}
