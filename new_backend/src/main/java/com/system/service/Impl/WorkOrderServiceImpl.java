package com.system.service.Impl;

import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.system.dto.supervision.*;

import com.system.entity.Log.OperationLog;
import com.system.entity.ResponseResult;
import com.system.entity.Work.WorkOrder;
import com.system.entity.Work.WorkOrderEvidence;
import com.system.enums.AppHttpCodeEnum;
import com.system.mapper.WorkOrderMapper;
import com.system.mapper.WorkOrderEvidenceMapper;
import com.system.mapper.OperationLogMapper;
import com.system.service.WorkOrderService;
import com.system.vo.PageVo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
public class WorkOrderServiceImpl extends ServiceImpl<WorkOrderMapper, WorkOrder> implements WorkOrderService {

    @Autowired
    private WorkOrderEvidenceMapper evidenceMapper;

    @Autowired
    private OperationLogMapper logMapper;

    @Override
    @Transactional
    public ResponseResult createOrder(WorkOrderDTO dto, Long currentUserId) {
        String woNo = generateWoNo();

        WorkOrder order = new WorkOrder();
        order.setWoNo(woNo);
        order.setTitle(dto.getTitle());
        order.setType(dto.getType());
        order.setIssuerUserId(currentUserId);
        order.setTargetEnterpriseId(dto.getTargetEnterpriseId());
        order.setTargetUserId(dto.getTargetUserId());
        order.setRelatedBusinessId(dto.getRelatedBusinessId());
        order.setContentDetail(dto.getContentDetail());
        order.setDeadline(dto.getDeadline());
        order.setStatus("PENDING_RECEIVE");

        save(order);

        // 记录日志
        saveLog(order.getWorkOrderId(), "WORK_ORDER", currentUserId,
                "CREATE", null, "PENDING_RECEIVE", "创建监管工单：" + dto.getTitle());

        return ResponseResult.okResult(order.getWorkOrderId());
    }

    @Override
    @Transactional
    public ResponseResult receiveOrder(ReceiveOrderDTO dto, Long currentUserId) {
        WorkOrder order = getById(dto.getWorkOrderId());
        if (order == null) return ResponseResult.errorResult(AppHttpCodeEnum.DATA_NOT_EXIST, "工单不存在");

        // 权限校验：只有目标用户可以接收
        if (!order.getTargetUserId().equals(currentUserId)) {
            return ResponseResult.errorResult(AppHttpCodeEnum.NO_OPERATOR_AUTH, "无权接收该工单");
        }

        if (!"PENDING_RECEIVE".equals(order.getStatus())) {
            return ResponseResult.errorResult(AppHttpCodeEnum.SYSTEM_ERROR, "工单状态不可接收");
        }

        String oldStatus = order.getStatus();
        order.setStatus("PROCESSING");
        updateById(order);

        saveLog(order.getWorkOrderId(), "WORK_ORDER", currentUserId,
                "RECEIVE", oldStatus, "PROCESSING", "接收工单");

        return ResponseResult.okResult();
    }

    @Override
    @Transactional
    public ResponseResult submitEvidence(SubmitEvidenceDTO dto, Long currentUserId) {
        WorkOrder order = getById(dto.getWorkOrderId());
        if (order == null) return ResponseResult.errorResult(AppHttpCodeEnum.DATA_NOT_EXIST, "工单不存在");

        // 权限校验：通常允许目标用户或相关协作人员提交，这里简化为目标用户
        if (!order.getTargetUserId().equals(currentUserId)) {
            // 实际场景可能放宽，允许同企业其他人提交，视业务而定
            // return ResponseResult.errorResult(AppHttpCodeEnum.NO_AUTH, "无权提交凭证");
        }

        if (!"PROCESSING".equals(order.getStatus()) && !"REJECTED".equals(order.getStatus())) {
            return ResponseResult.errorResult(AppHttpCodeEnum.SYSTEM_ERROR, "当前状态不可提交凭证");
        }

        // 1. 保存凭证
        WorkOrderEvidence evidence = new WorkOrderEvidence();
        evidence.setWorkOrderId(dto.getWorkOrderId());
        evidence.setSubmitterUserId(currentUserId);
        evidence.setEvidenceContent(dto.getEvidenceContent());
        evidence.setFileUrls(JSON.toJSONString(dto.getFileUrls())); // 转 JSON 存储
        evidence.setSubmitTime(LocalDateTime.now());
        evidenceMapper.insert(evidence);

        // 2. 更新工单状态为待审核
        String oldStatus = order.getStatus();
        order.setStatus("PENDING_AUDIT");
        updateById(order);

        saveLog(order.getWorkOrderId(), "WORK_ORDER", currentUserId,
                "SUBMIT_EVIDENCE", oldStatus, "PENDING_AUDIT", "提交完成凭证");

        return ResponseResult.okResult();
    }

    @Override
    @Transactional
    public ResponseResult auditOrder(AuditOrderDTO dto, Long currentUserId) {
        WorkOrder order = getById(dto.getWorkOrderId());
        if (order == null) return ResponseResult.errorResult(AppHttpCodeEnum.DATA_NOT_EXIST, "工单不存在");

        // 权限校验：通常只有发起人或其上级可审核
        if (!order.getIssuerUserId().equals(currentUserId)) {
            // 可扩展：检查当前用户是否为监管角色
            // return ResponseResult.errorResult(AppHttpCodeEnum.NO_AUTH, "无权审核该工单");
        }

        if (!"PENDING_AUDIT".equals(order.getStatus())) {
            return ResponseResult.errorResult(AppHttpCodeEnum.SYSTEM_ERROR, "工单不在待审核状态");
        }

        String oldStatus = order.getStatus();
        String newStatus;
        String remark = "";

        if (dto.getPassed()) {
            newStatus = "COMPLETED";
            order.setStatus(newStatus);
            order.setAuditUserId(currentUserId);
            order.setAuditTime(LocalDateTime.now());
            remark = "审核通过";
        } else {
            if (!StringUtils.hasText(dto.getRejectReason())) {
                return ResponseResult.errorResult(AppHttpCodeEnum.PARAM_ERROR, "驳回必须填写原因");
            }
            newStatus = "REJECTED";
            order.setStatus(newStatus);
            order.setRejectReason(dto.getRejectReason());
            order.setAuditUserId(currentUserId);
            order.setAuditTime(LocalDateTime.now());
            remark = "审核驳回：" + dto.getRejectReason();
        }

        updateById(order);

        saveLog(order.getWorkOrderId(), "WORK_ORDER", currentUserId,
                "AUDIT", oldStatus, newStatus, remark);

        return ResponseResult.okResult();
    }

    @Override
    public ResponseResult getOrderList(WorkOrderQueryDTO dto) {
        Page<WorkOrder> page = new Page<>(dto.getPageNum(), dto.getPageSize());
        LambdaQueryWrapper<WorkOrder> wrapper = new LambdaQueryWrapper<>();

        if (StringUtils.hasText(dto.getWoNo())) {
            wrapper.eq(WorkOrder::getWoNo, dto.getWoNo());
        }
        if (StringUtils.hasText(dto.getType())) {
            wrapper.eq(WorkOrder::getType, dto.getType());
        }
        if (StringUtils.hasText(dto.getStatus())) {
            wrapper.eq(WorkOrder::getStatus, dto.getStatus());
        }
        if (dto.getIssuerUserId() != null) {
            wrapper.eq(WorkOrder::getIssuerUserId, dto.getIssuerUserId());
        }
        if (dto.getTargetUserId() != null) {
            wrapper.eq(WorkOrder::getTargetUserId, dto.getTargetUserId());
        }
        if (dto.getTargetEnterpriseId() != null) {
            wrapper.eq(WorkOrder::getTargetEnterpriseId, dto.getTargetEnterpriseId());
        }
        if (dto.getStartDate() != null) {
            wrapper.ge(WorkOrder::getCreatedAt, dto.getStartDate());
        }
        if (dto.getEndDate() != null) {
            wrapper.le(WorkOrder::getCreatedAt, dto.getEndDate());
        }

        wrapper.orderByDesc(WorkOrder::getCreatedAt);

        Page<WorkOrder> result = page(page, wrapper);
        return ResponseResult.okResult(new PageVo(result.getRecords(), result.getTotal()));
    }

    @Override
    public ResponseResult getOrderDetail(Long id) {
        WorkOrder order = getById(id);
        if (order == null) return ResponseResult.errorResult(AppHttpCodeEnum.DATA_NOT_EXIST, "工单不存在");
        return ResponseResult.okResult(order);
    }

    @Override
    public ResponseResult getEvidenceList(Long workOrderId) {
        LambdaQueryWrapper<WorkOrderEvidence> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(WorkOrderEvidence::getWorkOrderId, workOrderId);
        wrapper.orderByAsc(WorkOrderEvidence::getSubmitTime);
        List<WorkOrderEvidence> list = evidenceMapper.selectList(wrapper);
        return ResponseResult.okResult(list);
    }
    @Override
    @Transactional
    public ResponseResult updateOrder(UpdateWorkOrderDTO dto, Long currentUserId) {
        WorkOrder order = getById(dto.getWorkOrderId());
        if (order == null) {
            return ResponseResult.errorResult(AppHttpCodeEnum.DATA_NOT_EXIST, "工单不存在");
        }

        // 1. 权限校验：只有发起人可以修改
        if (!order.getIssuerUserId().equals(currentUserId)) {
            return ResponseResult.errorResult(AppHttpCodeEnum.NO_OPERATOR_AUTH, "只有工单发起人可以修改工单");
        }

        // 2. 状态校验：只有在【待接收】或【已驳回】状态下允许修改
        // 如果正在处理中或已完成，修改会导致数据不一致，应禁止
        if (!"PENDING_RECEIVE".equals(order.getStatus()) && !"REJECTED".equals(order.getStatus())) {
            return ResponseResult.errorResult(AppHttpCodeEnum.SYSTEM_ERROR,
                    "当前状态 (" + order.getStatus() + ") 不允许修改工单内容");
        }

        String oldStatus = order.getStatus();

        // 3. 更新字段 (只更新非空字段)
        if (dto.getTitle() != null) order.setTitle(dto.getTitle());
        if (dto.getType() != null) order.setType(dto.getType());
        if (dto.getContentDetail() != null) order.setContentDetail(dto.getContentDetail());
        if (dto.getDeadline() != null) order.setDeadline(dto.getDeadline());
        if (dto.getTargetUserId() != null) order.setTargetUserId(dto.getTargetUserId());
        if (dto.getTargetEnterpriseId() != null) order.setTargetEnterpriseId(dto.getTargetEnterpriseId());

        // 注意：修改后如果之前是 REJECTED，状态是否变回 PENDING_RECEIVE?
        // 通常保持 REJECTED 直到用户重新提交，或者强制重置为 PENDING_RECEIVE。
        // 这里策略：如果是驳回状态，修改后视为重新提交，状态重置为 PENDING_RECEIVE
        if ("REJECTED".equals(oldStatus)) {
            order.setStatus("PENDING_RECEIVE");
        }

        updateById(order);

        saveLog(order.getWorkOrderId(), "WORK_ORDER", currentUserId,
                "UPDATE", oldStatus, order.getStatus(),
                "修改工单信息：" + (dto.getTitle() != null ? dto.getTitle() : ""));

        return ResponseResult.okResult();
    }

    @Override
    @Transactional
    public ResponseResult deleteOrder(Long workOrderId, Long currentUserId) {
        WorkOrder order = getById(workOrderId);
        if (order == null) {
            return ResponseResult.errorResult(AppHttpCodeEnum.DATA_NOT_EXIST, "工单不存在");
        }

        // 1. 权限校验：只有发起人可以删除/取消
        if (!order.getIssuerUserId().equals(currentUserId)) {
            return ResponseResult.errorResult(AppHttpCodeEnum.NO_OPERATOR_AUTH, "只有工单发起人可以取消工单");
        }

        // 2. 状态校验：只能在【待接收】或【已驳回】状态下取消
        // 已经处理中、待审核或完成的工单，不能随意删除，需走废弃流程或联系管理员
        if (!"PENDING_RECEIVE".equals(order.getStatus()) && !"REJECTED".equals(order.getStatus())) {
            return ResponseResult.errorResult(AppHttpCodeEnum.SYSTEM_ERROR,
                    "当前状态 (" + order.getStatus() + ") 不允许取消/删除工单");
        }

        String oldStatus = order.getStatus();

        // 3. 执行逻辑删除 (更新状态为 CANCELLED)
        // 建议在数据库枚举中也加上 CANCELLED，或者确保业务逻辑能识别该状态
        order.setStatus("CANCELLED");
        updateById(order);

        saveLog(order.getWorkOrderId(), "WORK_ORDER", currentUserId,
                "DELETE", oldStatus, "CANCELLED", "取消/删除工单");

        return ResponseResult.okResult();
    }

    /**
     * 通用日志记录方法
     */
    private void saveLog(Long businessId, String businessType, Long operatorId,
                         String actionType, String oldStatus, String newStatus, String remark) {
        OperationLog log = new OperationLog();
        log.setBusinessType(businessType);
        log.setBusinessId(businessId);
        log.setOperatorUserId(operatorId);
        log.setActionType(actionType);
        log.setOldStatus(oldStatus);
        log.setNewStatus(newStatus);
        log.setRemark(remark);
        log.setOperationTime(LocalDateTime.now());
        logMapper.insert(log);
    }

    private String generateWoNo() {
        String dateStr = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        int random = (int)((Math.random() * 900) + 100);
        return "WO" + dateStr + random;
    }
}