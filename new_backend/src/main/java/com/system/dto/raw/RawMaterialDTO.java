package com.system.dto.raw;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 新增/更新 原料基础信息 DTO
 */
@Data
public class RawMaterialDTO {
    private Long materialId; // 更新时使用

    @NotBlank(message = "原料名称不能为空")
    private String materialName;

    private String category;

    @NotBlank(message = "计量单位不能为空")
    private String unit;

    private String specStandard;
}
