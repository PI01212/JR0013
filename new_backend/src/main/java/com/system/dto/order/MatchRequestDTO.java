package com.system.dto.order;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

/**
 * 关联需求单 DTO (将采购单与一个或多个需求单绑定)
 */
@Data
public class MatchRequestDTO {
    @NotNull(message = "采购订单ID不能为空")
    private Long purchaseOrderId;

    @NotEmpty(message = "需求单ID列表不能为空")
    private List<Long> requestIds;
}
