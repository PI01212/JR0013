package com.system.dto.supervision;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 审核工单 DTO (监管方操作)
 */
@Data
public class AuditOrderDTO {
    @NotNull(message = "工单ID不能为空")
    private Long workOrderId;

    @NotNull(message = "审核结果不能为空")
    private Boolean passed; // true: 通过, false: 驳回

    private String rejectReason; // 驳回时必填
}
