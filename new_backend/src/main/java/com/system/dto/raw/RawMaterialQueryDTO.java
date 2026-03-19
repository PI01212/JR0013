package com.system.dto.raw;

import lombok.Data;

/**
 * 查询条件 DTO
 */
@Data
public class RawMaterialQueryDTO {
    private Integer pageNum = 1;
    private Integer pageSize = 10;

    // 原料筛选
    private String materialName;
    private String category;

    // 库存筛选
    private Long materialId;
    private String batchNo;
    private Boolean lowStock; // 是否只查低库存
}