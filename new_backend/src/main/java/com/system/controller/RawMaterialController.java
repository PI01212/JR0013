package com.system.controller;

import com.system.annotation.RequireAuth;
import com.system.dto.raw.*;
import com.system.entity.OrderLink.SalesOrder;
import com.system.entity.ProductAndStock.RawMaterial;
import com.system.entity.ResponseResult;
import com.system.service.RawMaterialService;
import com.system.service.RawMaterialStockService;
import jakarta.validation.Valid;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@Slf4j
@RestController
@RequestMapping("/raw")
public class RawMaterialController {

    @Autowired
    private RawMaterialService materialService;

    @Autowired
    private RawMaterialStockService stockService;
    @GetMapping("/list-simple")
    public ResponseResult getSimpleStudentList() {
        List<RawMaterial> lists = materialService.list();
        return ResponseResult.okResult(lists);
    }

    // ================= 原料基础信息管理 =================

    @PostMapping("/material/save")
    @RequireAuth
    public ResponseResult saveMaterial(@RequestBody @Valid RawMaterialDTO dto) {
        return materialService.saveMaterial(dto);
    }

    @DeleteMapping("/material/delete/{id}")
    @RequireAuth
    public ResponseResult deleteMaterial(@PathVariable Long id) {
        return materialService.deleteMaterial(id);
    }

    @PostMapping("/material/list")
    @RequireAuth
    public ResponseResult listMaterials(@RequestBody RawMaterialQueryDTO dto) {
        return materialService.getMaterialList(dto);
    }

    // ================= 原料库存管理 =================

    @PostMapping("/stock/upsert")
    @RequireAuth
    public ResponseResult upsertStock(@RequestBody @Valid RawMaterialStockDTO dto) {
        return stockService.upsertStock(dto);
    }

    @DeleteMapping("/stock/delete/{id}")
    @RequireAuth
    public ResponseResult deleteStock(@PathVariable Long id) {
        return stockService.deleteStock(id);
    }

    /**
     * 库存调整 (增加或减少)
     * Body: { "changeQty": 10.5 } 或 { "changeQty": -5.0 }
     */
    @PostMapping("/stock/adjust/{id}")
    @RequireAuth
    public ResponseResult adjustStock(@PathVariable Long id, @RequestBody AdjustQtyDTO dto) {
        return stockService.adjustStockQuantity(id, dto.getChangeQty());
    }

    @PostMapping("/stock/list")
    @RequireAuth
    public ResponseResult listStocks(@RequestBody RawMaterialQueryDTO dto) {
        return stockService.getStockList(dto);
    }
}

// 简单的内部 DTO 用于调整数量
@Data
class AdjustQtyDTO {
    private BigDecimal changeQty;
}