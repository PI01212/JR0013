package com.system.dto.order;

import lombok.Data;

import java.time.LocalDate;

/**
 * 查询条件 DTO
 */
@Data
public class SalesOrderQueryDTO {
    private Integer pageNum = 1;
    private Integer pageSize = 10;

    private String orderNo;
    private Long customerId;
    private Long followerUserId;
    private Long styleId;
    private String status;

    // 时间范围筛选 (可选)
    private LocalDate startDate;
    private LocalDate endDate;
}