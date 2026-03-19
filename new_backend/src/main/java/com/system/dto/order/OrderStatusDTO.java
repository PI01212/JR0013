package com.system.dto.order;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 订单状态变更 DTO
 */
@Data
public class OrderStatusDTO {
    @NotNull(message = "订单ID不能为空")
    private Long salesOrderId;

    @NotBlank(message = "状态不能为空")
    private String status; // PENDING_PROD, IN_PROD, DELIVERED, COMPLETED, CANCELLED

    private String remark; // 可选备注
}