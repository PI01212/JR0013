package com.system.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.system.dto.raw.RawMaterialQueryDTO;
import com.system.dto.raw.RawMaterialStockDTO;
import com.system.entity.ProductAndStock.RawMaterialStock;
import com.system.entity.ResponseResult;

import java.math.BigDecimal;

public interface RawMaterialStockService extends IService<RawMaterialStock> {
    ResponseResult upsertStock(RawMaterialStockDTO dto);
    ResponseResult deleteStock(Long id);
    ResponseResult getStockList(RawMaterialQueryDTO dto);
    ResponseResult adjustStockQuantity(Long stockId, BigDecimal changeQty); // 调整数量
}