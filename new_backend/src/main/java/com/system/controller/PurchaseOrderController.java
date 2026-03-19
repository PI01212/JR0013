package com.system.controller;

import com.system.annotation.RequireAuth;
import com.system.dto.order.*;
import com.system.entity.OrderLink.ProductionOrder;
import com.system.entity.OrderLink.PurchaseOrder;
import com.system.entity.ResponseResult;
import com.system.service.PurchaseOrderService;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/order/purchase")
public class PurchaseOrderController {

    @Autowired
    private PurchaseOrderService purchaseOrderService;
    @GetMapping("/list-simple")
    public ResponseResult getSimpleStudentList() {
        List<PurchaseOrder> lists = purchaseOrderService.list();
        return ResponseResult.okResult(lists);
    }
    /**
     * 创建采购订单
     */
    @PostMapping("/create")
    @RequireAuth
    public ResponseResult create(@RequestBody @Valid PurchaseOrderDTO dto) {
        Long currentUserId = getCurrentUserId(); // 替换为实际获取逻辑
        if (currentUserId == null) {
            return ResponseResult.errorResult(401, "用户未登录");
        }
        // 修正：确保使用正确的单号生成逻辑（在Service内部已处理）
        return purchaseOrderService.createOrder(dto, currentUserId);
    }

    /**
     * 更新采购订单
     */
    @PutMapping("/update")
    @RequireAuth
    public ResponseResult update(@RequestBody @Valid PurchaseOrderDTO dto) {
        return purchaseOrderService.updateOrder(dto);
    }

    /**
     * 取消采购订单
     */
    @DeleteMapping("/cancel/{id}")
    @RequireAuth
    public ResponseResult cancel(@PathVariable Long id) {
        return purchaseOrderService.cancelOrder(id);
    }

    /**
     * 关联需求单 (匹配)
     */
    @PostMapping("/match")
    @RequireAuth
    public ResponseResult match(@RequestBody @Valid MatchRequestDTO dto) {
        return purchaseOrderService.matchRequests(dto);
    }

    /**
     * 标记完成 (通常由入库回调触发，也可手动)
     */
    @PostMapping("/complete")
    @RequireAuth
    public ResponseResult complete(@RequestBody @Valid CompleteOrderDTO dto) {
        return purchaseOrderService.completeOrder(dto);
    }

    /**
     * 列表查询
     */
    @PostMapping("/list")
    @RequireAuth
    public ResponseResult list(@RequestBody PurchaseOrderQueryDTO dto) {
        return purchaseOrderService.getOrderList(dto);
    }

    /**
     * 详情查询
     */
    @GetMapping("/detail/{id}")
    @RequireAuth
    public ResponseResult detail(@PathVariable Long id) {
        return purchaseOrderService.getOrderDetail(id);
    }

    private Long getCurrentUserId() {
        // 模拟获取
        return 1L;
    }
}