package com.system.dto.order;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * 创建/更新采购订单 DTO
 */
@Data
public class PurchaseOrderDTO {
    private Long purchaseOrderId; // 更新时必填

    @NotNull(message = "原料ID不能为空", groups = CreateGroup.class)
    private Long materialId;

    @NotNull(message = "数量不能为空", groups = CreateGroup.class)
    @DecimalMin(value = "0.01", message = "数量必须大于0")
    private BigDecimal quantity;

    @NotNull(message = "单价不能为空", groups = CreateGroup.class)
    @DecimalMin(value = "0.00", message = "单价不能为负数")
    private BigDecimal unitPrice;

    private String supplierRemark;
    private String deliveryRequirement;

    @FutureOrPresent(message = "期望到货日期不能早于今天")
    private LocalDate expectedArrivalDate;

    // 可选：创建时直接关联的需求单ID列表
    private List<Long> requestIds;

    public interface CreateGroup {}
    public interface UpdateGroup {}
}