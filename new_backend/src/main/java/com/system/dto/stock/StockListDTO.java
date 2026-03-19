package com.system.dto.stock;

import lombok.Data;

@Data
public class StockListDTO {
    private Integer pageNum = 1;
    private Integer pageSize = 10;
    private Long styleId;       // 按款式筛选
    private String sizeSpec;    // 按尺码筛选
    private String colorSpec;   // 按颜色筛选
    private Boolean lowStock;   // 是否只查预警库存 (quantity <= threshold)
}