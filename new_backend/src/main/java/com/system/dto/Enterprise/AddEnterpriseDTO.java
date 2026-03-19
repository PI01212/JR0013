package com.system.dto.Enterprise;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 新增企业 DTO
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class AddEnterpriseDTO {
    @NotBlank(message = "企业名称不能为空")
    private String enterpriseName;

    @NotBlank(message = "统一社会信用代码不能为空")
    private String unifiedSocialCreditCode;

    @NotBlank(message = "企业类型不能为空")
    private String enterpriseType;

    private String address;
    private String contactPerson;
    private String contactPhone;
    private String mainCategory;

    // 默认状态为待审核(3)或正常(1)，由业务决定
    private Integer status = 3;
}
