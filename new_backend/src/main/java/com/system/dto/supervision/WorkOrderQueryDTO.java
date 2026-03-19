package com.system.dto.supervision;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 查询条件 DTO
 */
@Data
public class WorkOrderQueryDTO {
    private Integer pageNum = 1;
    private Integer pageSize = 10;

    private String woNo;
    private String type;
    private String status;
    private Long issuerUserId;
    private Long targetUserId;
    private Long targetEnterpriseId;

    private LocalDateTime startDate;
    private LocalDateTime endDate;
}