package com.system.dto.stock;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class UpsertStockDTO {
    @NotNull(message = "款式ID不能为空")
    private Long styleId;

    @NotBlank(message = "尺码不能为空")
    private String sizeSpec;

    @NotBlank(message = "颜色不能为空")
    private String colorSpec;

    @NotNull(message = "数量不能为空")
    @Min(value = 0, message = "数量不能为负数")
    private Integer quantity;

    private Integer warningThreshold = 10;
    private String warehouseLocation;
}