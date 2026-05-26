package com.mall.user.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class AddressRequest {
    @NotBlank private String receiverName;
    @NotBlank private String receiverPhone;
    @NotBlank private String province;
    @NotBlank private String city;
    @NotBlank private String district;
    @NotBlank private String detailAddress;
    private String postalCode;
    private Integer isDefault;
    private String tag;
}
