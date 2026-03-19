package com.system.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.system.dto.order.OrderStatusDTO;
import com.system.dto.order.SalesOrderDTO;
import com.system.dto.order.SalesOrderQueryDTO;
import com.system.entity.OrderLink.SalesOrder;
import com.system.entity.ResponseResult;

public interface SalesOrderService extends IService<SalesOrder> {
    ResponseResult createOrder(SalesOrderDTO dto);
    ResponseResult updateOrder(SalesOrderDTO dto);
    ResponseResult cancelOrder(Long id); // 逻辑删除/取消
    ResponseResult updateStatus(OrderStatusDTO dto);
    ResponseResult getOrderList(SalesOrderQueryDTO dto);
    ResponseResult getOrderDetail(Long id);
}