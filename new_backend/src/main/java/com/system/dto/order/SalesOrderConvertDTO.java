package com.system.dto.order;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;

// 辅助 DTO：销售转生产
@Data
public
class SalesOrderConvertDTO {
    @NotNull(message = "销售订单ID不能为空")
    private Long salesOrderId;

    @NotNull(message = "生产负责人ID不能为空")
    private Long producerUserId;

    private LocalDate planStartDate;
    private LocalDate planEndDate;
}