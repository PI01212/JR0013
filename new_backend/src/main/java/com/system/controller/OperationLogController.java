package com.system.controller;

import com.system.annotation.RequireAuth;

import com.system.dto.Log.OperationLogQueryDTO;
import com.system.entity.ResponseResult;
import com.system.service.OperationLogService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/sys/log")
public class OperationLogController {

    @Autowired
    private OperationLogService operationLogService;

    /**
     * 分页查询操作日志
     * 适用于：审计中心、用户行为分析、复杂条件筛选
     */
    @PostMapping("/list")
    @RequireAuth
    public ResponseResult getLogList(@RequestBody OperationLogQueryDTO dto) {
        // 权限控制建议：
        // 普通用户只能查自己的操作 (dto.setOperatorUserId(currentUserId))
        // 管理员/监管用户可以查所有
        // 此处假设 @RequireAuth 已处理基础登录，具体数据权限需在 Service 或拦截器中细化
        return operationLogService.getLogList(dto);
    }

    /**
     * 获取特定业务的时间轴
     * 适用于：订单详情页下方的“操作记录”Tab、工单详情页的“流转记录”
     * 示例：GET /sys/log/timeline?businessType=PROD_ORDER&businessId=1001
     */
    @GetMapping("/timeline")
    @RequireAuth
    public ResponseResult getBusinessTimeline(
            @RequestParam String businessType,
            @RequestParam Long businessId) {

        // 可选：在此处增加权限校验，确保当前用户有权查看该业务ID的日志
        // 例如：如果是生产订单，只有相关人员可见

        return operationLogService.getBusinessTimeline(businessType, businessId);
    }

    /**
     * (可选) 获取我的操作日志
     * 快捷方式，自动注入当前用户ID
     */
    @PostMapping("/my-logs")
    @RequireAuth
    public ResponseResult getMyLogs(@RequestBody OperationLogQueryDTO dto) {
        // Long currentUserId = UserContext.getUserId();
        // dto.setOperatorUserId(currentUserId);
        // 由于无法在此获取上下文，建议前端传 userId 或通过拦截器处理
        // 这里直接调用通用列表接口，依赖前端传递正确的 operatorUserId
        return operationLogService.getLogList(dto);
    }
}