package com.mall.seckill.controller;

import com.mall.common.context.RequestContext;
import com.mall.common.result.Result;
import com.mall.seckill.service.SeckillService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/seckill")
@RequiredArgsConstructor
public class SeckillController {

    private final SeckillService seckillService;

    @PostMapping("/execute")
    public Result<String> execute(@RequestParam Long activityId, @RequestParam Long skuId) {
        int result = seckillService.seckill(activityId, skuId, RequestContext.getUserId());
        if (result == 1) {
            return Result.ok("秒杀请求已提交，请等待结果");
        }
        return Result.fail("秒杀失败");
    }

    @PostMapping("/preload/{activityId}")
    public Result<Void> preloadStock(@PathVariable Long activityId) {
        seckillService.preloadStockToRedis(activityId);
        return Result.ok();
    }
}
