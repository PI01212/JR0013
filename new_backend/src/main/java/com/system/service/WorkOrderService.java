package com.system.service;


import com.baomidou.mybatisplus.extension.service.IService;
import com.system.dto.supervision.*;

import com.system.entity.ResponseResult;
import com.system.entity.Work.WorkOrder;

import java.util.List;

public interface WorkOrderService extends IService<WorkOrder> {
    ResponseResult createOrder(WorkOrderDTO dto, Long currentUserId);
    ResponseResult receiveOrder(ReceiveOrderDTO dto, Long currentUserId);
    ResponseResult submitEvidence(SubmitEvidenceDTO dto, Long currentUserId);
    ResponseResult auditOrder(AuditOrderDTO dto, Long currentUserId);
    ResponseResult getOrderList(WorkOrderQueryDTO dto);
    ResponseResult getOrderDetail(Long id);
    ResponseResult getEvidenceList(Long workOrderId);

    ResponseResult updateOrder(UpdateWorkOrderDTO dto, Long currentUserId);

    ResponseResult deleteOrder(Long workOrderId, Long currentUserId);
}