package com.system.dto.Customer;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.constraints.NotNull;
/**
 * 新增客户 DTO
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class AddCustomerDTO {
    @NotBlank(message = "客户名称不能为空")
    private String customerName;

    @NotBlank(message = "联系方式不能为空")
    private String contactInfo;

    private String cooperationCategory;

    // 多个标签用逗号分隔，例如："价格敏感,急需交货,高品质"
    private String preferenceTags;

    private String level = "NORMAL"; // 默认为普通

    @NotNull(message = "负责跟进的跟单员ID不能为空")
    private Long followerUserId;
}