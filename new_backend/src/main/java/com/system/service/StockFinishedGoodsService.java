package com.system.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.system.dto.stock.StockListDTO;
import com.system.dto.stock.UpsertStockDTO;
import com.system.entity.ProductAndStock.FinishedGoodsStock;
import com.system.entity.ResponseResult;

public interface StockFinishedGoodsService extends IService<FinishedGoodsStock > {
    ResponseResult upsertStock(UpsertStockDTO dto);

    ResponseResult deleteStock(Long id);

    ResponseResult getStockList(StockListDTO dto);
}
