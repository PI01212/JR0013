package com.system.dto.order;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 创建原料需求单 DTO
 */
@Data
public class MaterialRequestDTO {

    // 如果是基于生产订单自动生成，可传入 prodOrderId
    // 如果是人工提报，以下字段必填
    private Long prodOrderId;

    @NotNull(message = "原料ID不能为空", groups = CreateGroup.class)
    private Long materialId;

    @NotNull(message = "需求数量不能为空", groups = CreateGroup.class)
    @DecimalMin(value = "0.01", message = "需求数量必须大于0")
    private BigDecimal requiredQuantity;

    @NotNull(message = "需求日期不能为空", groups = CreateGroup.class)
    @FutureOrPresent(message = "需求日期不能早于今天")
    private LocalDate requiredDate;

    private String remark;

    public interface CreateGroup {}
}