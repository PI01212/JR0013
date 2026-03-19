package com.system.dto.Customer;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 更新客户 DTO
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class UpdateCustomerDTO {
    @NotNull(message = "客户ID不能为空")
    private Long customerId;

    private String customerName;
    private String contactInfo;
    private String cooperationCategory;
    private String preferenceTags;
    private String level;
    private Long followerUserId;
}
