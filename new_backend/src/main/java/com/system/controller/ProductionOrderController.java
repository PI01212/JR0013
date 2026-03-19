package com.system.controller;

import com.system.annotation.RequireAuth;
import com.system.dto.order.*;
import com.system.entity.OrderLink.ProductionOrder;
import com.system.entity.OrderLink.SalesOrder;
import com.system.entity.ResponseResult;
import com.system.service.ProductionOrderService;
import com.system.service.SalesOrderService;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/order/production")
public class ProductionOrderController {

    @Autowired
    private ProductionOrderService productionOrderService;
    @Autowired
    private SalesOrderService salesOrderService;
    @GetMapping("/list-simple")
    public ResponseResult getSimpleStudentList() {
        List<ProductionOrder> lists = productionOrderService.list();
        return ResponseResult.okResult(lists);
    }

    /**
     * 从销售订单转为生产订单 (最常用)
     */
    @PostMapping("/convert")
    @RequireAuth
    public ResponseResult convertFromSales(@RequestBody @Valid SalesOrderConvertDTO dto) {
        return productionOrderService.createFromSales(dto);
    }

    /**
     * 独立创建生产订单 (补单场景)
     */
    @PostMapping("/create")
    @RequireAuth
    public ResponseResult createStandalone(@RequestBody @Valid ProductionOrderDTO dto) {
        return productionOrderService.createStandalone(dto);
    }

    /**
     * 进度动作：开工 / 完工
     * Body: { "prodOrderId": 123, "action": "START" } 或 "FINISH"
     */
    @PostMapping("/progress")
    @RequireAuth
    public ResponseResult progress(@RequestBody @Valid ProdProgressDTO dto) {
        return productionOrderService.progressAction(dto);
    }

    /**
     * 发货录入
     */
    @PostMapping("/deliver")
    @RequireAuth
    public ResponseResult deliver(@RequestBody @Valid ProdDeliveryDTO dto) {
        return productionOrderService.deliverOrder(dto);
    }

    /**
     * 取消/删除生产订单 (仅限 PENDING)
     */
    @DeleteMapping("/cancel/{id}")
    @RequireAuth
    public ResponseResult cancel(@PathVariable Long id) {
        return productionOrderService.cancelOrder(id);
    }

    /**
     * 列表查询
     */
    @PostMapping("/list")
    @RequireAuth
    public ResponseResult list(@RequestBody ProdOrderQueryDTO dto) {
        return productionOrderService.getOrderList(dto);
    }

    /**
     * 详情查询
     */
    @GetMapping("/detail/{id}")
    @RequireAuth
    public ResponseResult detail(@PathVariable Long id) {
        return productionOrderService.getOrderDetail(id);
    }
}