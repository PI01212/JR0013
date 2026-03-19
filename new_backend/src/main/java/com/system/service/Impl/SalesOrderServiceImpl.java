package com.system.service.Impl;



import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.system.dto.order.*;

import com.system.entity.OrderLink.SalesOrder;
import com.system.entity.ResponseResult;
import com.system.enums.AppHttpCodeEnum;
import com.system.mapper.SalesOrderMapper;
import com.system.service.SalesOrderService;
import com.system.vo.PageVo;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Service
public class SalesOrderServiceImpl extends ServiceImpl<SalesOrderMapper, SalesOrder> implements SalesOrderService {

    // 注意：此处未注入 CustomerService/UserService/StyleService 以避免循环依赖
    // 依赖校验通过 数据库外键约束 + 尝试捕获异常 或 简单的 exists 查询 (若必须) 实现
    // 最佳实践：在 Controller 层或独立 Validator 中校验 ID 存在性，或者依靠 DB 外键报错

    @Override
    @Transactional
    public ResponseResult createOrder(SalesOrderDTO dto) {
        // 1. 基础校验 (DTO 已做 @Validated)

        // 2. 生成订单号 (格式: SOyyyyMMddHHmmss + 随机数/序列)
        String orderNo = generateOrderNo();

        // 3. 计算总金额
        BigDecimal totalAmount = dto.getUnitPrice().multiply(new BigDecimal(dto.getQuantity()));

        SalesOrder order = new SalesOrder();
        order.setOrderNo(orderNo);
        order.setCustomerId(dto.getCustomerId());
        order.setFollowerUserId(dto.getFollowerUserId());
        order.setStyleId(dto.getStyleId());
        order.setSizeSpec(dto.getSizeSpec());
        order.setColorSpec(dto.getColorSpec());
        order.setQuantity(dto.getQuantity());
        order.setUnitPrice(dto.getUnitPrice());
        order.setTotalAmount(totalAmount);
        order.setDeliveryRequirement(dto.getDeliveryRequirement());
        order.setExpectedDeliveryDate(dto.getExpectedDeliveryDate());
        order.setStatus("PENDING_PROD"); // 默认状态
        order.setProducerUserId(dto.getProducerUserId());
        // created_at 由数据库默认值处理

        try {
            save(order);
        } catch (Exception e) {
            // 捕获外键约束异常 (客户/用户/款式不存在)
            if (e.getMessage().contains("fk_sales_cust"))
                return ResponseResult.errorResult(AppHttpCodeEnum.SYSTEM_ERROR, "客户不存在");
            if (e.getMessage().contains("fk_sales_follower") || e.getMessage().contains("fk_sales_producer"))
                return ResponseResult.errorResult(AppHttpCodeEnum.SYSTEM_ERROR, "跟单员或生产对接人用户不存在");
            if (e.getMessage().contains("fk_sales_style"))
                return ResponseResult.errorResult(AppHttpCodeEnum.SYSTEM_ERROR, "款式不存在");
            throw e;
        }

        return ResponseResult.okResult(order.getSalesOrderId());
    }

    @Override
    @Transactional
    public ResponseResult updateOrder(SalesOrderDTO dto) {
        if (dto.getSalesOrderId() == null) {
            return ResponseResult.errorResult(AppHttpCodeEnum.PARAM_ERROR, "订单ID不能为空");
        }

        SalesOrder existing = getById(dto.getSalesOrderId());
        if (existing == null) {
            return ResponseResult.errorResult(AppHttpCodeEnum.DATA_NOT_EXIST, "订单不存在");
        }

        // 状态限制：只有 PENDING_PROD 可以修改核心信息
        if (!"PENDING_PROD".equals(existing.getStatus())) {
            return ResponseResult.errorResult(AppHttpCodeEnum.SYSTEM_ERROR, "订单已进入生产流程，不可修改核心信息，请联系管理员");
        }

        // 重新计算总额
        BigDecimal totalAmount = dto.getUnitPrice().multiply(new BigDecimal(dto.getQuantity()));

        existing.setSizeSpec(dto.getSizeSpec());
        existing.setColorSpec(dto.getColorSpec());
        existing.setQuantity(dto.getQuantity());
        existing.setUnitPrice(dto.getUnitPrice());
        existing.setTotalAmount(totalAmount);
        existing.setDeliveryRequirement(dto.getDeliveryRequirement());
        existing.setExpectedDeliveryDate(dto.getExpectedDeliveryDate());
        if (dto.getProducerUserId() != null) {
            existing.setProducerUserId(dto.getProducerUserId());
        }

        updateById(existing);
        return ResponseResult.okResult();
    }

    @Override
    @Transactional
    public ResponseResult cancelOrder(Long id) {
        SalesOrder order = getById(id);
        if (order == null) {
            return ResponseResult.errorResult(AppHttpCodeEnum.DATA_NOT_EXIST, "订单不存在");
        }

        if ("COMPLETED".equals(order.getStatus()) || "CANCELLED".equals(order.getStatus())) {
            return ResponseResult.errorResult(AppHttpCodeEnum.SYSTEM_ERROR, "当前状态不可取消");
        }

        order.setStatus("CANCELLED");
        updateById(order);
        return ResponseResult.okResult();
    }

    @Override
    @Transactional
    public ResponseResult updateStatus(OrderStatusDTO dto) {
        SalesOrder order = getById(dto.getSalesOrderId());
        if (order == null) {
            return ResponseResult.errorResult(AppHttpCodeEnum.DATA_NOT_EXIST, "订单不存在");
        }

        String currentStatus = order.getStatus();
        String newStatus = dto.getStatus();

        // 简单状态机校验
        if ("CANCELLED".equals(currentStatus) || "COMPLETED".equals(currentStatus)) {
            return ResponseResult.errorResult(AppHttpCodeEnum.SYSTEM_ERROR, "订单已终结，不可变更状态");
        }

        // 特定流转校验 (可根据需求扩展)
        if ("PENDING_PROD".equals(currentStatus) && !"IN_PROD".equals(newStatus) && !"CANCELLED".equals(newStatus)) {
            // 允许直接跳变吗？通常不允许，这里做宽松处理，仅禁止非法跳变
        }

        order.setStatus(newStatus);
        if ("COMPLETED".equals(newStatus)) {
            order.setCompletedAt(LocalDateTime.now());
        }

        updateById(order);
        return ResponseResult.okResult();
    }

    @Override
    public ResponseResult getOrderList(SalesOrderQueryDTO dto) {
        Page<SalesOrder> page = new Page<>(dto.getPageNum(), dto.getPageSize());
        LambdaQueryWrapper<SalesOrder> wrapper = new LambdaQueryWrapper<>();

        if (StringUtils.hasText(dto.getOrderNo())) {
            wrapper.eq(SalesOrder::getOrderNo, dto.getOrderNo());
        }
        if (dto.getCustomerId() != null) {
            wrapper.eq(SalesOrder::getCustomerId, dto.getCustomerId());
        }
        if (dto.getFollowerUserId() != null) {
            wrapper.eq(SalesOrder::getFollowerUserId, dto.getFollowerUserId());
        }
        if (dto.getStyleId() != null) {
            wrapper.eq(SalesOrder::getStyleId, dto.getStyleId());
        }
        if (StringUtils.hasText(dto.getStatus())) {
            wrapper.eq(SalesOrder::getStatus, dto.getStatus());
        }

        // 时间范围筛选 (基于 created_at)
        if (dto.getStartDate() != null) {
            wrapper.ge(SalesOrder::getCreatedAt, dto.getStartDate().atStartOfDay());
        }
        if (dto.getEndDate() != null) {
            wrapper.le(SalesOrder::getCreatedAt, dto.getEndDate().atTime(23, 59, 59));
        }

        wrapper.orderByDesc(SalesOrder::getCreatedAt);

        Page<SalesOrder> result = page(page, wrapper);
        return ResponseResult.okResult(new PageVo(result.getRecords(), result.getTotal()));
    }

    @Override
    public ResponseResult getOrderDetail(Long id) {
        SalesOrder order = getById(id);
        if (order == null) {
            return ResponseResult.errorResult(AppHttpCodeEnum.DATA_NOT_EXIST, "订单不存在");
        }
        return ResponseResult.okResult(order);
    }

    /**
     * 生成订单号：SO + 年月日时分秒 + 3位随机数
     */
    private String generateOrderNo() {
        String dateStr = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        int random = (int)((Math.random() * 900) + 100); // 100-999
        return "SO" + dateStr + random;
    }
}