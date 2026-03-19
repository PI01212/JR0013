package com.system.service.Impl;


import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.system.dto.raw.RawMaterialQueryDTO;
import com.system.dto.raw.RawMaterialStockDTO;
import com.system.entity.ProductAndStock.RawMaterialStock;
import com.system.entity.ResponseResult;
import com.system.enums.AppHttpCodeEnum;
import com.system.mapper.RawMaterialStockMapper;
import com.system.service.RawMaterialStockService;
import com.system.vo.PageVo;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Service
public class RawMaterialStockServiceImpl extends ServiceImpl<RawMaterialStockMapper, RawMaterialStock> implements RawMaterialStockService {

    @Override
    @Transactional
    public ResponseResult upsertStock(RawMaterialStockDTO dto) {
        // 策略：如果传入了 stockId，则更新；否则根据 materialId + batchNo 查找，存在则更新，不存在则新增

        RawMaterialStock targetStock = null;

        if (dto.getStockId() != null) {
            targetStock = getById(dto.getStockId());
        } else {
            // 尝试根据 原料+批次 查找
            LambdaQueryWrapper<RawMaterialStock> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(RawMaterialStock::getMaterialId, dto.getMaterialId());

            // 批次号可能为空，需要特殊处理
            if (StringUtils.hasText(dto.getBatchNo())) {
                wrapper.eq(RawMaterialStock::getBatchNo, dto.getBatchNo());
            } else {
                wrapper.isNull(RawMaterialStock::getBatchNo);
            }

            targetStock = getOne(wrapper);
        }

        try {
            if (targetStock != null) {
                // --- 更新模式 ---
                // 注意：这里是覆盖数量还是累加？通常入库单是覆盖或累加。
                // 假设 DTO 中的 quantity 是当前该批次的总数量（覆盖）
                targetStock.setQuantity(dto.getQuantity());

                if (dto.getUnitPrice() != null) targetStock.setUnitPrice(dto.getUnitPrice());
                if (dto.getWarningThreshold() != null) targetStock.setWarningThreshold(dto.getWarningThreshold());
                if (dto.getStorageDate() != null) targetStock.setStorageDate(dto.getStorageDate());
                if (dto.getSupplierEnterpriseId() != null) targetStock.setSupplierEnterpriseId(dto.getSupplierEnterpriseId());
                if (StringUtils.hasText(dto.getBatchNo())) targetStock.setBatchNo(dto.getBatchNo());

                updateById(targetStock);
            } else {
                // --- 新增模式 ---
                RawMaterialStock newStock = new RawMaterialStock();
                newStock.setMaterialId(dto.getMaterialId());
                newStock.setBatchNo(dto.getBatchNo());
                newStock.setQuantity(dto.getQuantity());
                newStock.setUnitPrice(dto.getUnitPrice());
                newStock.setWarningThreshold(dto.getWarningThreshold());
                newStock.setStorageDate(dto.getStorageDate() != null ? dto.getStorageDate() : LocalDate.now());
                newStock.setSupplierEnterpriseId(dto.getSupplierEnterpriseId());

                save(newStock);
            }
            return ResponseResult.okResult();

        } catch (DataIntegrityViolationException e) {
            // 捕获外键约束失败 (原料不存在 或 供应商不存在)
            if (e.getMessage().contains("fk_raw_mat_def")) {
                return ResponseResult.errorResult(AppHttpCodeEnum.SYSTEM_ERROR, "关联的原料不存在，请检查 materialId");
            }
            if (e.getMessage().contains("fk_raw_mat_sup")) {
                return ResponseResult.errorResult(AppHttpCodeEnum.SYSTEM_ERROR, "关联的供应商不存在，请检查 supplierEnterpriseId");
            }
            throw e;
        }
    }

    @Override
    @Transactional
    public ResponseResult deleteStock(Long id) {
        removeById(id);
        return ResponseResult.okResult();
    }

    @Override
    @Transactional
    public ResponseResult adjustStockQuantity(Long stockId, BigDecimal changeQty) {
        RawMaterialStock stock = getById(stockId);
        if (stock == null) {
            return ResponseResult.errorResult(AppHttpCodeEnum.SYSTEM_ERROR, "库存记录不存在");
        }

        BigDecimal newQty = stock.getQuantity().add(changeQty);
        if (newQty.compareTo(BigDecimal.ZERO) < 0) {
            return ResponseResult.errorResult(AppHttpCodeEnum.SYSTEM_ERROR, "调整后的库存数量不能为负数");
        }

        stock.setQuantity(newQty);
        updateById(stock);
        return ResponseResult.okResult();
    }

    @Override
    public ResponseResult getStockList(RawMaterialQueryDTO dto) {
        Page<RawMaterialStock> page = new Page<>(dto.getPageNum(), dto.getPageSize());
        LambdaQueryWrapper<RawMaterialStock> wrapper = new LambdaQueryWrapper<>();

        if (dto.getMaterialId() != null) {
            wrapper.eq(RawMaterialStock::getMaterialId, dto.getMaterialId());
        }
        if (StringUtils.hasText(dto.getBatchNo())) {
            wrapper.eq(RawMaterialStock::getBatchNo, dto.getBatchNo());
        }

        // 低库存预警：quantity <= warning_threshold
        if (Boolean.TRUE.equals(dto.getLowStock())) {
            wrapper.apply("quantity <= warning_threshold");
        }

        wrapper.orderByDesc(RawMaterialStock::getStorageDate);

        Page<RawMaterialStock> result = page(page, wrapper);
        return ResponseResult.okResult(new PageVo(result.getRecords(), result.getTotal()));
    }
}