package com.system.controller;

import com.system.annotation.RequireAuth;
import com.system.dto.order.*;
import com.system.entity.OrderLink.SalesOrder;
import com.system.entity.ResponseResult;
import com.system.entity.User.User;
import com.system.service.SalesOrderService;
import jakarta.validation.Valid;
import jakarta.validation.groups.Default;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/order/sales")
public class SalesOrderController {

    @Autowired
    private SalesOrderService salesOrderService;
    @GetMapping("/list-simple")
    public ResponseResult getSimpleStudentList() {
        List<SalesOrder> lists = salesOrderService.list();
        return ResponseResult.okResult(lists);
    }

    /**
     * 创建销售订单
     */
    @PostMapping("/create")
    @RequireAuth
    public ResponseResult create(@RequestBody @Validated(SalesOrderDTO.CreateGroup.class) SalesOrderDTO dto) {
        return salesOrderService.createOrder(dto);
    }

    /**
     * 更新销售订单 (仅限待生产状态)
     */
    @PutMapping("/update")
    @RequireAuth
    public ResponseResult update(@RequestBody @Validated(SalesOrderDTO.UpdateGroup.class) SalesOrderDTO dto) {
        return salesOrderService.updateOrder(dto);
    }

    /**
     * 取消订单 (逻辑删除)
     */
    @DeleteMapping("/cancel/{id}")
    @RequireAuth
    public ResponseResult cancel(@PathVariable Long id) {
        return salesOrderService.cancelOrder(id);
    }

    /**
     * 变更订单状态 (如：转为生产中、已发货)
     */
    @PostMapping("/status")
    @RequireAuth
    public ResponseResult changeStatus(@RequestBody @Valid OrderStatusDTO dto) {
        return salesOrderService.updateStatus(dto);
    }

    /**
     * 订单列表查询
     */
    @PostMapping("/list")
    @RequireAuth
    public ResponseResult list(@RequestBody SalesOrderQueryDTO dto) {
        return salesOrderService.getOrderList(dto);
    }

    /**
     * 订单详情
     */
    @GetMapping("/detail/{id}")
    @RequireAuth
    public ResponseResult detail(@PathVariable Long id) {
        return salesOrderService.getOrderDetail(id);
    }
}