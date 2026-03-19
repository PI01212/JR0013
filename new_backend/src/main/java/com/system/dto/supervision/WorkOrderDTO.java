package com.system.dto.supervision;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 创建/更新监管工单 DTO
 */
@Data
public class WorkOrderDTO {
    private Long workOrderId; // 更新时使用

    @NotBlank(message = "标题不能为空", groups = CreateGroup.class)
    private String title;

    @NotNull(message = "工单类型不能为空", groups = CreateGroup.class)
    private String type; // SALES_CHECK, PROD_CHECK, etc.

    @NotNull(message = "目标负责人ID不能为空", groups = CreateGroup.class)
    private Long targetUserId;

    private Long targetEnterpriseId; // 可选，若用户属于企业可自动填充

    private Long relatedBusinessId; // 关联的业务订单ID

    @NotBlank(message = "详细内容不能为空", groups = CreateGroup.class)
    private String contentDetail;

    @NotNull(message = "截止时间不能为空", groups = CreateGroup.class)
    @Future(message = "截止时间必须是未来时间")
    private LocalDateTime deadline;

    public interface CreateGroup {}
    public interface UpdateGroup {}
}