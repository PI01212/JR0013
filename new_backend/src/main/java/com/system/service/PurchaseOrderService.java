package com.system.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.system.dto.order.*;
import com.system.entity.OrderLink.PurchaseOrder;
import com.system.entity.ResponseResult;

public interface PurchaseOrderService extends IService<PurchaseOrder> {
    ResponseResult createOrder(PurchaseOrderDTO dto, Long currentUserId);
    ResponseResult updateOrder(PurchaseOrderDTO dto);
    ResponseResult cancelOrder(Long id);
    ResponseResult matchRequests(MatchRequestDTO dto);
    ResponseResult completeOrder(CompleteOrderDTO dto);
    ResponseResult getOrderList(PurchaseOrderQueryDTO dto);
    ResponseResult getOrderDetail(Long id);
}