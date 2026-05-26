package com.mall.user.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.mall.common.context.RequestContext;
import com.mall.common.exception.BaseException;
import com.mall.common.result.ResultCode;
import com.mall.user.dto.AddressRequest;
import com.mall.user.entity.UmsAddress;
import com.mall.user.mapper.UmsAddressMapper;
import com.mall.user.service.AddressService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AddressServiceImpl implements AddressService {

    private final UmsAddressMapper addressMapper;

    @Override
    public List<UmsAddress> listByMemberId(Long memberId) {
        return addressMapper.selectList(new LambdaQueryWrapper<UmsAddress>()
                .eq(UmsAddress::getMemberId, memberId)
                .eq(UmsAddress::getStatus, 1)
                .orderByDesc(UmsAddress::getIsDefault));
    }

    @Override
    public UmsAddress getById(Long id) {
        UmsAddress addr = addressMapper.selectById(id);
        if (addr == null) throw new BaseException(ResultCode.NOT_FOUND, "地址不存在");
        return addr;
    }

    @Override
    public UmsAddress getDefault(Long memberId) {
        return addressMapper.selectOne(new LambdaQueryWrapper<UmsAddress>()
                .eq(UmsAddress::getMemberId, memberId)
                .eq(UmsAddress::getIsDefault, 1)
                .eq(UmsAddress::getStatus, 1));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void save(AddressRequest request) {
        UmsAddress addr = BeanUtil.copyProperties(request, UmsAddress.class);
        addr.setMemberId(RequestContext.getUserId());
        if (request.getIsDefault() != null && request.getIsDefault() == 1) {
            clearDefault(addr.getMemberId());
        }
        addressMapper.insert(addr);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(Long id, AddressRequest request) {
        UmsAddress addr = getById(id);
        BeanUtil.copyProperties(request, addr);
        if (request.getIsDefault() != null && request.getIsDefault() == 1) {
            clearDefault(addr.getMemberId());
        }
        addressMapper.updateById(addr);
    }

    @Override
    public void delete(Long id) {
        UmsAddress addr = getById(id);
        addr.setStatus(0);
        addressMapper.updateById(addr);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void setDefault(Long id, Long memberId) {
        clearDefault(memberId);
        UmsAddress addr = getById(id);
        addr.setIsDefault(1);
        addressMapper.updateById(addr);
    }

    private void clearDefault(Long memberId) {
        addressMapper.update(null, new LambdaUpdateWrapper<UmsAddress>()
                .eq(UmsAddress::getMemberId, memberId)
                .set(UmsAddress::getIsDefault, 0));
    }
}
