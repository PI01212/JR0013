package com.system.dto.Log;

import lombok.Data;
import java.time.LocalDateTime;

/**
 * 操作日志查询条件 DTO
 */
@Data
public class OperationLogQueryDTO {

    private Integer pageNum = 1;
    private Integer pageSize = 20; // 日志通常数据量大，默认每页20条

    /**
     * 业务类型 (精确匹配)
     * 例如：SALES_ORDER, PROD_ORDER, WORK_ORDER
     */
    private String businessType;

    /**
     * 业务ID (精确匹配)
     * 与 businessType 配合使用，用于追踪特定单据
     */
    private Long businessId;

    /**
     * 操作人ID (精确匹配)
     * 用于审计特定用户的行为
     */
    private Long operatorUserId;

    /**
     * 动作类型 (模糊或精确匹配，视需求而定，此处做精确)
     * 例如：CREATE, AUDIT_PASS
     */
    private String actionType;

    /**
     * 开始时间
     */
    private LocalDateTime startTime;

    /**
     * 结束时间
     */
    private LocalDateTime endTime;

    /**
     * 排序方式：ASC (正序，默认), DESC (倒序)
     */
    private String sortOrder = "ASC";
}