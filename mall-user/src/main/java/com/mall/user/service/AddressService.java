package com.mall.user.service;

import com.mall.user.dto.AddressRequest;
import com.mall.user.entity.UmsAddress;

import java.util.List;

public interface AddressService {
    List<UmsAddress> listByMemberId(Long memberId);
    UmsAddress getById(Long id);
    UmsAddress getDefault(Long memberId);
    void save(AddressRequest request);
    void update(Long id, AddressRequest request);
    void delete(Long id);
    void setDefault(Long id, Long memberId);
}
