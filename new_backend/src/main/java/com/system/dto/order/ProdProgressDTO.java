package com.system.dto.order;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 生产进度变更 DTO (开工/完工)
 */
@Data
public class ProdProgressDTO {
    @NotNull(message = "生产订单ID不能为空")
    private Long prodOrderId;

    // 动作类型：START (开工), FINISH (完工)
    @NotBlank(message = "动作类型不能为空")
    private String action;
}