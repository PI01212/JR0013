package com.system.dto.supervision;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 接收工单 DTO (目标用户操作)
 */
@Data
public class ReceiveOrderDTO {
    @NotNull(message = "工单ID不能为空")
    private Long workOrderId;
}