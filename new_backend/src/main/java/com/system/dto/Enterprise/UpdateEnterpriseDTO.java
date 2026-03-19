package com.system.dto.Enterprise;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 更新企业 DTO
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class UpdateEnterpriseDTO {
    @NotNull(message = "企业ID不能为空")
    private Long enterpriseId;

    private String enterpriseName;

    // 信用代码通常不允许随意修改，如果必须改，需再次校验唯一性
    private String unifiedSocialCreditCode;

    private String enterpriseType;
    private String address;
    private String contactPerson;
    private String contactPhone;
    private String mainCategory;
    private Integer status;
    private Integer qualityScore;
}
