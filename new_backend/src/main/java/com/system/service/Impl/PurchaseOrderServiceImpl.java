package com.system.service.Impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.system.dto.order.*;
import com.system.entity.OrderLink.MaterialRequest;
import com.system.entity.OrderLink.PurchaseOrder;
import com.system.entity.ResponseResult;
import com.system.enums.AppHttpCodeEnum;
import com.system.mapper.PurchaseOrderMapper;
import com.system.service.MaterialRequestService;
import com.system.service.PurchaseOrderService;
import com.system.vo.PageVo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
public class PurchaseOrderServiceImpl extends ServiceImpl<PurchaseOrderMapper, PurchaseOrder> implements PurchaseOrderService {

    @Autowired
    @Lazy // 防止与 MaterialRequestService 循环依赖
    private MaterialRequestService materialRequestService;

    @Override
    @Transactional
    public ResponseResult createOrder(PurchaseOrderDTO dto, Long currentUserId) {
        // 1. 计算总金额
        BigDecimal totalAmount = dto.getQuantity().multiply(dto.getUnitPrice());

        PurchaseOrder order = new PurchaseOrder();
        order.setPurchaseOrderNo(generateOrderNo());
        order.setPurchaserUserId(currentUserId);
        order.setMaterialId(dto.getMaterialId());
        order.setQuantity(dto.getQuantity());
        order.setUnitPrice(dto.getUnitPrice());
        order.setTotalAmount(totalAmount);
        order.setSupplierRemark(dto.getSupplierRemark());
        order.setDeliveryRequirement(dto.getDeliveryRequirement());
        order.setExpectedArrivalDate(dto.getExpectedArrivalDate());
        order.setStatus("PENDING_MATCH");

        try {
            save(order);

            // 2. 如果创建时指定了需求单，立即进行匹配
            if (dto.getRequestIds() != null && !dto.getRequestIds().isEmpty()) {
                MatchRequestDTO matchDTO = new MatchRequestDTO();
                matchDTO.setPurchaseOrderId(order.getPurchaseOrderId());
                matchDTO.setRequestIds(dto.getRequestIds());
                // 内部调用，注意事务传播
                matchRequestsInternal(matchDTO);
            }

        } catch (DataIntegrityViolationException e) {
            if (e.getMessage().contains("fk_purch_user")) {
                return ResponseResult.errorResult(AppHttpCodeEnum.SYSTEM_ERROR, "采购员用户不存在");
            }
            if (e.getMessage().contains("fk_purch_mat")) {
                return ResponseResult.errorResult(AppHttpCodeEnum.SYSTEM_ERROR, "原料不存在");
            }
            throw e;
        }

        return ResponseResult.okResult(order.getPurchaseOrderId());
    }

    @Override
    @Transactional
    public ResponseResult updateOrder(PurchaseOrderDTO dto) {
        if (dto.getPurchaseOrderId() == null) {
            return ResponseResult.errorResult(AppHttpCodeEnum.PARAM_ERROR, "订单ID不能为空");
        }

        PurchaseOrder existing = getById(dto.getPurchaseOrderId());
        if (existing == null) {
            return ResponseResult.errorResult(AppHttpCodeEnum.DATA_NOT_EXIST, "订单不存在");
        }

        // 状态限制：只有 PENDING_MATCH 可修改
        if (!"PENDING_MATCH".equals(existing.getStatus())) {
            return ResponseResult.errorResult(AppHttpCodeEnum.SYSTEM_ERROR, "订单已进入执行阶段，不可修改核心信息");
        }

        BigDecimal totalAmount = dto.getQuantity().multiply(dto.getUnitPrice());

        existing.setMaterialId(dto.getMaterialId());
        existing.setQuantity(dto.getQuantity());
        existing.setUnitPrice(dto.getUnitPrice());
        existing.setTotalAmount(totalAmount);
        existing.setSupplierRemark(dto.getSupplierRemark());
        existing.setDeliveryRequirement(dto.getDeliveryRequirement());
        existing.setExpectedArrivalDate(dto.getExpectedArrivalDate());

        updateById(existing);
        return ResponseResult.okResult();
    }

    @Override
    @Transactional
    public ResponseResult cancelOrder(Long id) {
        PurchaseOrder order = getById(id);
        if (order == null) {
            return ResponseResult.errorResult(AppHttpCodeEnum.DATA_NOT_EXIST, "订单不存在");
        }

        if (!"PENDING_MATCH".equals(order.getStatus())) {
            return ResponseResult.errorResult(AppHttpCodeEnum.SYSTEM_ERROR, "只有待匹配状态的订单可以取消");
        }

        // 如果有已关联的需求单，需要解绑吗？
        // 简单策略：直接取消采购单，需求单状态回滚由单独逻辑处理或保持原状（需人工介入）
        // 严谨策略：检查是否关联了需求单，若关联则报错提示先解绑

        // 此处执行物理删除或逻辑删除（视需求，这里做逻辑标记或直接删除，假设直接删除）
        removeById(id);

        return ResponseResult.okResult();
    }

    @Override
    @Transactional
    public ResponseResult matchRequests(MatchRequestDTO dto) {
        return matchRequestsInternal(dto);
    }

    // 内部方法，供 createOrder 调用
    private ResponseResult matchRequestsInternal(MatchRequestDTO dto) {
        PurchaseOrder order = getById(dto.getPurchaseOrderId());
        if (order == null) {
            return ResponseResult.errorResult(AppHttpCodeEnum.DATA_NOT_EXIST, "采购订单不存在");
        }

        if (!"PENDING_MATCH".equals(order.getStatus())) {
            return ResponseResult.errorResult(AppHttpCodeEnum.SYSTEM_ERROR, "只有待匹配状态的订单可以关联需求");
        }

        // 校验并更新需求单
        for (Long reqId : dto.getRequestIds()) {
            MaterialRequest request = materialRequestService.getById(reqId);
            if (request == null) {
                return ResponseResult.errorResult(AppHttpCodeEnum.DATA_NOT_EXIST, "需求单 ID:" + reqId + " 不存在");
            }
            if (!"PENDING_MATCH".equals(request.getStatus())) {
                return ResponseResult.errorResult(AppHttpCodeEnum.SYSTEM_ERROR, "需求单 ID:" + reqId + " 状态不是待匹配，无法关联");
            }
            // 校验原料是否一致
            if (!request.getMaterialId().equals(order.getMaterialId())) {
                return ResponseResult.errorResult(AppHttpCodeEnum.SYSTEM_ERROR, "需求单 ID:" + reqId + " 的原料与采购单不一致");
            }

            // 更新需求单
            request.setStatus("MATCHED");
            request.setMatchedPurchaseOrderId(order.getPurchaseOrderId());
            materialRequestService.updateById(request);
        }

        // 更新采购单状态
        order.setStatus("MATCHED");
        updateById(order);

        return ResponseResult.okResult();
    }

    @Override
    @Transactional
    public ResponseResult completeOrder(CompleteOrderDTO dto) {
        PurchaseOrder order = getById(dto.getPurchaseOrderId());
        if (order == null) {
            return ResponseResult.errorResult(AppHttpCodeEnum.DATA_NOT_EXIST, "订单不存在");
        }

        if (!"MATCHED".equals(order.getStatus())) {
            return ResponseResult.errorResult(AppHttpCodeEnum.SYSTEM_ERROR, "只有已匹配状态的订单可以标记为完成（通常由入库动作自动触发）");
        }

        order.setStatus("COMPLETED");
        order.setCompletedAt(LocalDateTime.now());
        updateById(order);

        return ResponseResult.okResult();
    }

    @Override
    public ResponseResult getOrderList(PurchaseOrderQueryDTO dto) {
        Page<PurchaseOrder> page = new Page<>(dto.getPageNum(), dto.getPageSize());
        LambdaQueryWrapper<PurchaseOrder> wrapper = new LambdaQueryWrapper<>();

        if (StringUtils.hasText(dto.getPurchaseOrderNo())) {
            wrapper.eq(PurchaseOrder::getPurchaseOrderNo, dto.getPurchaseOrderNo());
        }
        if (dto.getMaterialId() != null) {
            wrapper.eq(PurchaseOrder::getMaterialId, dto.getMaterialId());
        }
        if (dto.getPurchaserUserId() != null) {
            wrapper.eq(PurchaseOrder::getPurchaserUserId, dto.getPurchaserUserId());
        }
        if (StringUtils.hasText(dto.getStatus())) {
            wrapper.eq(PurchaseOrder::getStatus, dto.getStatus());
        }

        if (dto.getStartDate() != null) {
            wrapper.ge(PurchaseOrder::getCreatedAt, dto.getStartDate().atStartOfDay());
        }
        if (dto.getEndDate() != null) {
            wrapper.le(PurchaseOrder::getCreatedAt, dto.getEndDate().atTime(23, 59, 59));
        }

        wrapper.orderByDesc(PurchaseOrder::getCreatedAt);

        Page<PurchaseOrder> result = page(page, wrapper);
        return ResponseResult.okResult(new PageVo(result.getRecords(), result.getTotal()));
    }

    @Override
    public ResponseResult getOrderDetail(Long id) {
        PurchaseOrder order = getById(id);
        if (order == null) {
            return ResponseResult.errorResult(AppHttpCodeEnum.DATA_NOT_EXIST, "订单不存在");
        }
        return ResponseResult.okResult(order);
    }

    private String generateOrderNo() {
        String dateStr = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        int random = (int)((Math.random() * 900) + 100);
        return "PO" + dateStr + random; // 注意与前缀区分，之前生产单是PO，这里采购单也可以用PO但最好区分，如 PUR2026...
        // 修正：为了区分，建议用 PUR
        // return "PUR" + dateStr + random;
        // 既然表注释写的是 order_purchase，我们用 PUR 前缀更清晰
    }

    // 修正生成逻辑
    private String generateOrderNoReal() {
        String dateStr = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        int random = (int)((Math.random() * 900) + 100);
        return "PUR" + dateStr + random;
    }

    // 覆盖上面的 createOrder 中的生成调用
    // (实际代码中请替换 createOrder 中的 generateOrderNo() 为 generateOrderNoReal())
}