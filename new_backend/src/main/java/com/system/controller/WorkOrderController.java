package com.system.controller;

import com.system.annotation.RequireAuth;
import com.system.dto.supervision.*;
import com.system.entity.ResponseResult;
import com.system.service.WorkOrderService;
import com.system.utils.AuthUtils;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/supervision/work-order")
public class WorkOrderController {

    @Autowired
    private WorkOrderService workOrderService;

    /**
     * 发起监管工单
     */
    @PostMapping("/create")
    @RequireAuth
    public ResponseResult create(@RequestBody @Valid WorkOrderDTO dto) {
        Long currentUserId = getCurrentUserId(); // 替换为实际获取逻辑
        return workOrderService.createOrder(dto, currentUserId);
    }

    /**
     * 接收工单 (目标用户操作)
     */
    @PostMapping("/receive")
    @RequireAuth
    public ResponseResult receive(@RequestBody @Valid ReceiveOrderDTO dto) {
        Long currentUserId = getCurrentUserId();
        return workOrderService.receiveOrder(dto, currentUserId);
    }

    /**
     * 提交凭证/反馈 (目标用户操作)
     */
    @PostMapping("/evidence")
    @RequireAuth
    public ResponseResult submitEvidence(@RequestBody @Valid SubmitEvidenceDTO dto) {
        Long currentUserId = getCurrentUserId();
        return workOrderService.submitEvidence(dto, currentUserId);
    }

    /**
     * 审核工单 (监管方操作)
     */
    @PostMapping("/audit")
    @RequireAuth
    public ResponseResult audit(@RequestBody @Valid AuditOrderDTO dto) {
        Long currentUserId = getCurrentUserId();
        return workOrderService.auditOrder(dto, currentUserId);
    }

    /**
     * 工单列表
     */
    @PostMapping("/list")
    @RequireAuth
    public ResponseResult list(@RequestBody WorkOrderQueryDTO dto) {
        return workOrderService.getOrderList(dto);
    }

    /**
     * 工单详情
     */
    @GetMapping("/detail/{id}")
    @RequireAuth
    public ResponseResult detail(@PathVariable Long id) {
        return workOrderService.getOrderDetail(id);
    }

    /**
     * 查看工单凭证列表
     */
    @GetMapping("/evidence/{workOrderId}")
    @RequireAuth
    public ResponseResult evidenceList(@PathVariable Long workOrderId) {
        return workOrderService.getEvidenceList(workOrderId);
    }
    /**
     * 修改工单 (仅发起人可改，且状态需为待接收或已驳回)
     */
    @PostMapping("/update")
    @RequireAuth
    public ResponseResult update(@RequestBody @Valid UpdateWorkOrderDTO dto) {
        Long currentUserId = getCurrentUserId();
        return workOrderService.updateOrder(dto, currentUserId);
    }

    /**
     * 删除/取消工单 (逻辑删除，仅发起人可操作)
     */
    @PostMapping("/delete")
    @RequireAuth
    public ResponseResult delete(@RequestBody @Valid DeleteWorkOrderDTO dto) { // 需新建一个简单的含ID的DTO，或直接传Map/Long
        Long currentUserId = getCurrentUserId();
        // 为了规范，建议新建一个 DeleteWorkOrderDTO 包含 workOrderId，这里假设你有一个
        return workOrderService.deleteOrder(dto.getWorkOrderId(), currentUserId);
    }

    // 模拟获取用户ID
    private Long getCurrentUserId() {
        Long userId = AuthUtils.getCurrentUserId();
        return userId;
    }
}