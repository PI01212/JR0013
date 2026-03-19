package com.system.controller;

import com.system.annotation.RequireAuth;
import com.system.dto.order.*;
import com.system.entity.ResponseResult;
import com.system.service.MaterialRequestService;
import com.system.utils.AuthUtils;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/order/material-request")
public class MaterialRequestController {

    @Autowired
    private MaterialRequestService materialRequestService;

    /**
     * 提报原料需求
     * 当前登录用户ID 通常从 SecurityContext 或 Token 解析获取，此处模拟传入或通过注解注入
     */
    @PostMapping("/create")
    @RequireAuth
    public ResponseResult create(@RequestBody @Valid MaterialRequestDTO dto) {
        // 假设有一个工具类可以从上下文获取当前用户ID
        Long currentUserId = getCurrentUserId(); // 伪代码：实际请替换为你的用户上下文获取逻辑
        if (currentUserId == null) {
            return ResponseResult.errorResult(401, "用户未登录");
        }
        return materialRequestService.createRequest(dto, currentUserId);
    }

    /**
     * 取消需求单
     */
    @DeleteMapping("/cancel/{id}")
    @RequireAuth
    public ResponseResult cancel(@PathVariable Long id) {
        return materialRequestService.cancelRequest(id);
    }

    /**
     * 匹配采购订单 (采购端操作)
     */
    @PostMapping("/match")
    @RequireAuth
    public ResponseResult match(@RequestBody @Valid MatchPurchaseDTO dto) {
        return materialRequestService.matchPurchaseOrder(dto);
    }

    /**
     * 确认原料到货 (库管/采购端操作)
     */
    @PostMapping("/arrive")
    @RequireAuth
    public ResponseResult arrive(@RequestBody @Valid ArriveConfirmDTO dto) {
        return materialRequestService.confirmArrival(dto);
    }

    /**
     * 需求单列表
     */
    @PostMapping("/list")
    @RequireAuth
    public ResponseResult list(@RequestBody MaterialRequestQueryDTO dto) {
        return materialRequestService.getRequestList(dto);
    }

    /**
     * 需求单详情
     */
    @GetMapping("/detail/{id}")
    @RequireAuth
    public ResponseResult detail(@PathVariable Long id) {
        return materialRequestService.getRequestDetail(id);
    }

    // 模拟获取当前用户ID的方法
    private Long getCurrentUserId() {
        Long userId = AuthUtils.getCurrentUserId();
        // 实际项目中：return UserContext.getUserId();
        return userId;
    }
}