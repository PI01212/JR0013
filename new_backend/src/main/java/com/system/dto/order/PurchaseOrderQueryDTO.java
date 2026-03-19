package com.system.dto.order;

import lombok.Data;

import java.time.LocalDate;

/**
 * 查询条件 DTO
 */
@Data
public class PurchaseOrderQueryDTO {
    private Integer pageNum = 1;
    private Integer pageSize = 10;

    private String purchaseOrderNo;
    private Long materialId;
    private Long purchaserUserId;
    private String status; // PENDING_MATCH, MATCHED, COMPLETED

    private LocalDate startDate;
    private LocalDate endDate;
}