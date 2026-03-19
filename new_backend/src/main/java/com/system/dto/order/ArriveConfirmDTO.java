package com.system.dto.order;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 确认到货 DTO (库管/采购端操作)
 */
@Data
public class ArriveConfirmDTO {
    @NotNull(message = "需求单ID不能为空")
    private Long requestId;
}
