package com.system.dto.supervision;

import lombok.Data;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDateTime;

@Data
public class UpdateWorkOrderDTO {

    @NotNull(message = "工单ID不能为空")
    private Long workOrderId;

    @Size(max = 100, message = "标题长度不能超过100")
    private String title;

    // 类型通常不允许随意修改，若业务允许可放开
    private String type;

    @Size(max = 2000, message = "详细内容过长")
    private String contentDetail;

    private LocalDateTime deadline;

    private Long targetUserId;

    private Long targetEnterpriseId;
}