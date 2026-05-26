package com.mall.user.feign;

import com.mall.common.result.Result;
import com.mall.user.entity.UmsAddress;
import com.mall.user.entity.UmsMember;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(name = "mall-user", path = "/user")
public interface MemberFeignClient {

    @GetMapping("/member/{id}")
    Result<UmsMember> getMemberById(@PathVariable("id") Long id);

    @GetMapping("/address/{id}")
    Result<UmsAddress> getAddressById(@PathVariable("id") Long id);

    @PostMapping("/member/integration/update")
    Result<Void> updateIntegration(@RequestParam("memberId") Long memberId,
                                    @RequestParam("changeType") Integer changeType,
                                    @RequestParam("changeValue") Integer changeValue,
                                    @RequestParam("remark") String remark);
}
