package com.system.controller;
import com.system.annotation.RequireAuth;
import com.system.dto.prod.*;
import com.system.dto.stock.*;
import com.system.entity.OrderLink.SalesOrder;
import com.system.entity.ProductAndStock.ShoeStyle;
import com.system.entity.ResponseResult;
import com.system.service.SalesOrderService;
import com.system.service.ShoeStyleService;
import com.system.service.StockFinishedGoodsService;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/prod")
public class ProdController {

    @Autowired private ShoeStyleService styleService;
    @Autowired private StockFinishedGoodsService stockService;
    @GetMapping("/list-simple")
    public ResponseResult getSimpleStudentList() {
        List<ShoeStyle> lists = styleService.list();
        return ResponseResult.okResult(lists);
    }

        // ================= 款式管理 =================

    @PostMapping("/style/add")
    @RequireAuth
    public ResponseResult addStyle(@RequestBody @Valid AddStyleDTO dto) {
        return styleService.addStyle(dto);
    }

    @PutMapping("/style/update")
    @RequireAuth
    public ResponseResult updateStyle(@RequestBody @Valid UpdateStyleDTO dto) {
        return styleService.updateStyle(dto);
    }

    @DeleteMapping("/style/delete/{id}")
    @RequireAuth
    public ResponseResult deleteStyle(@PathVariable Long id) {
        return styleService.deleteStyle(id);
    }

    @PostMapping("/style/list")
    @RequireAuth
    public ResponseResult listStyles(@RequestBody StyleListDTO dto) {
        return styleService.getStyleList(dto);
    }

    // ================= 库存管理 =================

    /**
     * 库存 Upsert：新增或更新
     * 根据 style_id + size + color 自动判断是入库(累加/覆盖)还是新建规格
     */
    @PostMapping("/stock/upsert")
    @RequireAuth
    public ResponseResult upsertStock(@RequestBody @Valid UpsertStockDTO dto) {
        return stockService.upsertStock(dto);
    }

    @DeleteMapping("/stock/delete/{id}")
    @RequireAuth
    public ResponseResult deleteStock(@PathVariable Long id) {
        return stockService.deleteStock(id);
    }

    @PostMapping("/stock/list")
    @RequireAuth
    public ResponseResult listStocks(@RequestBody StockListDTO dto) {
        return stockService.getStockList(dto);
    }

}