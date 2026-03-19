package com.system.dto.order;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 完成采购单 DTO (触发出库/入库流程后调用)
 */
@Data
public class CompleteOrderDTO {
    @NotNull(message = "采购订单ID不能为空")
    private Long purchaseOrderId;
}
