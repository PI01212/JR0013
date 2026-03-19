package com.system.dto.order;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;

/**
 * 创建生产订单 DTO
 */
@Data
public class ProductionOrderDTO {
    // 如果是从销售订单转生产，只需传 salesOrderId
    // 如果是独立创建，则需传详细信息
    private Long salesOrderId;

    @NotNull(message = "生产负责人ID不能为空", groups = CreateGroup.class)
    private Long producerUserId;

    @NotNull(message = "款式ID不能为空", groups = CreateGroup.class)
    private Long styleId;

    @NotNull(message = "数量不能为空", groups = CreateGroup.class)
    @Min(value = 1, message = "数量必须大于0")
    private Integer quantity;

    @FutureOrPresent(message = "计划开始日期不能早于今天")
    private LocalDate planStartDate;

    @Future(message = "计划结束日期必须是未来")
    private LocalDate planEndDate;

    public interface CreateGroup {}
}
