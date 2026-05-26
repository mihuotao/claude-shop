package com.mall.user.controller;

import com.mall.common.context.RequestContext;
import com.mall.common.result.Result;
import com.mall.user.dto.AddressRequest;
import com.mall.user.entity.UmsAddress;
import com.mall.user.service.AddressService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/user/address")
@RequiredArgsConstructor
public class AddressController {

    private final AddressService addressService;

    @GetMapping("/list")
    public Result<List<UmsAddress>> list() {
        return Result.ok(addressService.listByMemberId(RequestContext.getUserId()));
    }

    @GetMapping("/{id}")
    public Result<UmsAddress> getById(@PathVariable Long id) {
        return Result.ok(addressService.getById(id));
    }

    @GetMapping("/default")
    public Result<UmsAddress> getDefault() {
        return Result.ok(addressService.getDefault(RequestContext.getUserId()));
    }

    @PostMapping
    public Result<Void> save(@RequestBody AddressRequest request) {
        addressService.save(request);
        return Result.ok();
    }

    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @RequestBody AddressRequest request) {
        addressService.update(id, request);
        return Result.ok();
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        addressService.delete(id);
        return Result.ok();
    }

    @PutMapping("/{id}/default")
    public Result<Void> setDefault(@PathVariable Long id) {
        addressService.setDefault(id, RequestContext.getUserId());
        return Result.ok();
    }
}
