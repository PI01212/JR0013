package com.system.dto.raw;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 原料库存 Upsert DTO (新增或更新)
 */
@Data
public class RawMaterialStockDTO {
    private Long stockId; // 更新特定批次时使用，若为空则尝试匹配或新增

    @NotNull(message = "原料ID不能为空")
    private Long materialId;

    private String batchNo; // 批次号可为空，若为空则视为混批

    @NotNull(message = "数量不能为空")
    @DecimalMin(value = "0.00", message = "数量不能为负数")
    private BigDecimal quantity;

    @DecimalMin(value = "0.00", message = "单价不能为负数")
    private BigDecimal unitPrice;

    @DecimalMin(value = "0.00", message = "预警阈值不能为负数")
    private BigDecimal warningThreshold;

    private LocalDate storageDate;

    private Long supplierEnterpriseId;
}
