package com.system.service.Impl;


import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.system.dto.order.*;
import com.system.entity.OrderLink.MaterialRequest;
import com.system.entity.OrderLink.PurchaseOrder;
import com.system.entity.ResponseResult;
import com.system.enums.AppHttpCodeEnum;
import com.system.mapper.MaterialRequestMapper;
import com.system.service.MaterialRequestService;
import com.system.service.PurchaseOrderService;
import com.system.vo.PageVo;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Service
@Slf4j
public class MaterialRequestServiceImpl extends ServiceImpl<MaterialRequestMapper, MaterialRequest> implements MaterialRequestService {

    // 注意：此处未注入 ProductionOrderService 或 RawMaterialService
    // 依靠数据库外键 (fk_req_prod, fk_req_mat) 保证数据存在性
    // 如果需要校验生产订单状态，可使用 @Lazy 注入 ProductionOrderService
    @Autowired
    private PurchaseOrderService purchaseOrderService;
    @Override
    @Transactional
    public ResponseResult createRequest(MaterialRequestDTO dto, Long currentUserId) {
        // 1. 基础校验 (DTO 已做 @Validated)

        // 2. 生成需求单号
        String requestNo = generateRequestNo();

        MaterialRequest request = new MaterialRequest();
        request.setRequestNo(requestNo);
        request.setProdOrderId(dto.getProdOrderId());
        request.setRequesterUserId(currentUserId); // 从登录上下文获取
        request.setMaterialId(dto.getMaterialId());
        request.setRequiredQuantity(dto.getRequiredQuantity());
        request.setRequiredDate(dto.getRequiredDate());
        request.setStatus("PENDING_MATCH"); // 初始状态
        request.setRemark(dto.getRemark());

        try {
            save(request);
        } catch (DataIntegrityViolationException e) {
            if (e.getMessage().contains("fk_req_prod")) {
                return ResponseResult.errorResult(AppHttpCodeEnum.SYSTEM_ERROR, "关联的生产订单不存在");
            }
            if (e.getMessage().contains("fk_req_mat")) {
                return ResponseResult.errorResult(AppHttpCodeEnum.SYSTEM_ERROR, "关联的原料不存在");
            }
            if (e.getMessage().contains("fk_req_user")) {
                return ResponseResult.errorResult(AppHttpCodeEnum.SYSTEM_ERROR, "提报人用户不存在");
            }
            throw e;
        }

        return ResponseResult.okResult(request.getRequestId());
    }

    @Override
    @Transactional
    public ResponseResult cancelRequest(Long id) {
        MaterialRequest request = getById(id);
        if (request == null) {
            return ResponseResult.errorResult(AppHttpCodeEnum.DATA_NOT_EXIST, "需求单不存在");
        }

        if (!"PENDING_MATCH".equals(request.getStatus())) {
            return ResponseResult.errorResult(AppHttpCodeEnum.SYSTEM_ERROR, "只有待匹配状态的需求单可以取消");
        }

        request.setStatus("CANCELLED");
        updateById(request);
        return ResponseResult.okResult();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ResponseResult matchPurchaseOrder(MatchPurchaseDTO dto) {
        // 1. 校验并获取物料需求单
        MaterialRequest request = getById(dto.getRequestId());
        if (request == null) {
            return ResponseResult.errorResult(AppHttpCodeEnum.DATA_NOT_EXIST, "需求单不存在");
        }

        if (!"PENDING_MATCH".equals(request.getStatus())) {
            return ResponseResult.errorResult(AppHttpCodeEnum.SYSTEM_ERROR,
                    "只有待匹配状态的需求单可以进行匹配操作。当前状态：" + request.getStatus());
        }

        // 2. 校验并获取采购订单
        // 假设你已经注入了 PurchaseOrderService
        PurchaseOrder purchaseOrder = purchaseOrderService.getById(dto.getPurchaseOrderId());

        if (purchaseOrder == null) {
            return ResponseResult.errorResult(AppHttpCodeEnum.DATA_NOT_EXIST, "采购订单不存在");
        }

        // 3. 校验采购订单状态
        // 只有 PENDING_MATCH 状态的采购订单才能被匹配
        if (!"PENDING_MATCH".equals(purchaseOrder.getStatus())) {
            return ResponseResult.errorResult(AppHttpCodeEnum.SYSTEM_ERROR,
                    "该采购订单当前状态不可被匹配（需为 PENDING_MATCH）。当前状态：" + purchaseOrder.getStatus());
        }

        // 4. 【核心逻辑】双向更新

        // 4.1 更新需求单：状态变为 MATCHED，并记录关联的采购订单ID
        request.setStatus("MATCHED");
        request.setMatchedPurchaseOrderId(dto.getPurchaseOrderId());
        boolean reqUpdated = updateById(request);

        // 4.2 更新采购订单：状态变为 MATCHED
        // 使用 LambdaUpdateWrapper 避免创建新对象或全量更新
        LambdaUpdateWrapper<PurchaseOrder> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(PurchaseOrder::getPurchaseOrderId, dto.getPurchaseOrderId())
                .set(PurchaseOrder::getStatus, "MATCHED");
        // 可选：如果需要记录匹配时间，可以在采购订单表加个字段 matched_at，然后 .set(PurchaseOrder::getMatchedAt, LocalDateTime.now())

        boolean poUpdated = purchaseOrderService.update(updateWrapper);

        if (!reqUpdated || !poUpdated) {
            // 理论上不会发生，因为 updateById 和 update 失败通常意味着数据库异常，事务会自动回滚
            // 这里抛出异常以确保事务回滚逻辑明确
            throw new RuntimeException("匹配操作更新数据库失败");
        }

        log.info("✅ 匹配成功：需求单 [{}] <-> 采购订单 [{}]", request.getRequestNo(), purchaseOrder.getPurchaseOrderNo());

        return ResponseResult.okResult("匹配成功");
    }

    @Override
    @Transactional
    public ResponseResult confirmArrival(ArriveConfirmDTO dto) {
        MaterialRequest request = getById(dto.getRequestId());
        if (request == null) {
            return ResponseResult.errorResult(AppHttpCodeEnum.DATA_NOT_EXIST, "需求单不存在");
        }

        if (!"MATCHED".equals(request.getStatus())) {
            return ResponseResult.errorResult(AppHttpCodeEnum.SYSTEM_ERROR, "只有已匹配状态的需求单可以确认到货");
        }

        request.setStatus("ARRIVED");
        updateById(request);

        // 可选：触发生产订单的原料就绪检查逻辑

        return ResponseResult.okResult();
    }

    @Override
    public ResponseResult getRequestList(MaterialRequestQueryDTO dto) {
        Page<MaterialRequest> page = new Page<>(dto.getPageNum(), dto.getPageSize());
        LambdaQueryWrapper<MaterialRequest> wrapper = new LambdaQueryWrapper<>();

        if (StringUtils.hasText(dto.getRequestNo())) {
            wrapper.eq(MaterialRequest::getRequestNo, dto.getRequestNo());
        }
        if (dto.getProdOrderId() != null) {
            wrapper.eq(MaterialRequest::getProdOrderId, dto.getProdOrderId());
        }
        if (dto.getMaterialId() != null) {
            wrapper.eq(MaterialRequest::getMaterialId, dto.getMaterialId());
        }
        if (StringUtils.hasText(dto.getStatus())) {
            wrapper.eq(MaterialRequest::getStatus, dto.getStatus());
        }
        if (dto.getRequesterUserId() != null) {
            wrapper.eq(MaterialRequest::getRequesterUserId, dto.getRequesterUserId());
        }

        if (dto.getStartDate() != null) {
            wrapper.ge(MaterialRequest::getRequiredDate, dto.getStartDate());
        }
        if (dto.getEndDate() != null) {
            wrapper.le(MaterialRequest::getRequiredDate, dto.getEndDate());
        }

        wrapper.orderByDesc(MaterialRequest::getCreatedAt);

        Page<MaterialRequest> result = page(page, wrapper);
        return ResponseResult.okResult(new PageVo(result.getRecords(), result.getTotal()));
    }

    @Override
    @Transactional(readOnly = true)
    public ResponseResult getRequestDetail(Long id) {
        MaterialRequest request = getById(id);

        if (request == null) {
            return ResponseResult.errorResult(AppHttpCodeEnum.DATA_NOT_EXIST, "需求单不存在");
        }
        return ResponseResult.okResult(request);
    }

    /**
     * 生成需求单号：MR + 年月日时分秒 + 3位随机数
     */
    private String generateRequestNo() {
        String dateStr = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        int random = (int)((Math.random() * 900) + 100);
        return "MR" + dateStr + random;
    }
}