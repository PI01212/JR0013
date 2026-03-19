package com.system.dto.order;

import lombok.Data;

import java.time.LocalDate;

/**
 * 查询条件 DTO
 */
@Data
public class ProdOrderQueryDTO {
    private Integer pageNum = 1;
    private Integer pageSize = 10;

    private String prodOrderNo;
    private Long salesOrderId;
    private Long producerUserId;
    private Long styleId;
    private String status;

    private LocalDate startDateRange; // 筛选计划开始时间
    private LocalDate endDateRange;
}