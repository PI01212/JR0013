package com.system.dto.order;


import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 匹配采购订单 DTO (采购端操作)
 */
@Data
public class MatchPurchaseDTO {
    @NotNull(message = "需求单ID不能为空")
    private Long requestId;

    @NotNull(message = "采购订单ID不能为空")
    private Long purchaseOrderId;
}