package com.system.service;


import com.baomidou.mybatisplus.extension.service.IService;
import com.system.dto.order.*;
import com.system.entity.OrderLink.ProductionOrder;
import com.system.entity.ResponseResult;

public interface ProductionOrderService extends IService<ProductionOrder> {
    ResponseResult createFromSales(SalesOrderConvertDTO dto); // 从销售订单转化
    ResponseResult createStandalone(ProductionOrderDTO dto);  // 独立创建
    ResponseResult updatePlan(ProductionOrderDTO dto);        // 更新计划
    ResponseResult progressAction(ProdProgressDTO dto);       // 开工/完工
    ResponseResult deliverOrder(ProdDeliveryDTO dto);         // 发货
    ResponseResult cancelOrder(Long id);                      // 取消/删除
    ResponseResult getOrderList(ProdOrderQueryDTO dto);
    ResponseResult getOrderDetail(Long id);
}