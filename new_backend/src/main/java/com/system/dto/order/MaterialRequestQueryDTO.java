package com.system.dto.order;

import lombok.Data;

import java.time.LocalDate;

@Data
public class MaterialRequestQueryDTO {
    private Integer pageNum = 1;
    private Integer pageSize = 10;

    private String requestNo;
    private Long prodOrderId;
    private Long materialId;
    private String status; // PENDING_MATCH, MATCHED, ARRIVED, CANCELLED
    private Long requesterUserId;

    private LocalDate startDate;
    private LocalDate endDate;
}