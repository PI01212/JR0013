package com.system.dto.supervision;
import lombok.Data;
import jakarta.validation.constraints.NotNull;
@Data
public class DeleteWorkOrderDTO {
    @NotNull(message = "工单ID不能为空")
    private Long workOrderId;
}