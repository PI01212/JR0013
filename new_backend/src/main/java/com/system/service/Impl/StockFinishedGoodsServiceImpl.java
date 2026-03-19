package com.system.service.Impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.system.dto.stock.*;

import com.system.entity.ProductAndStock.FinishedGoodsStock;
import com.system.entity.ResponseResult;
import com.system.enums.AppHttpCodeEnum;
import com.system.mapper.StockFinishedGoodsMapper;
import com.system.service.StockFinishedGoodsService;
import com.system.service.ShoeStyleService;
import com.system.vo.PageVo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class StockFinishedGoodsServiceImpl extends ServiceImpl<StockFinishedGoodsMapper, FinishedGoodsStock> implements StockFinishedGoodsService {

    @Autowired
    @Lazy
    private ShoeStyleService styleService;

    /**
     * 核心逻辑：如果记录存在则更新，不存在则新增
     * 利用数据库的唯一索引 uk_style_spec 保证数据一致性
     */
    @Override
    @Transactional
    public ResponseResult upsertStock(UpsertStockDTO dto) {
        // 1. 校验款式是否存在
        if (!styleService.getById(dto.getStyleId()).equals(null)) {
            // 简单校验，实际应判断是否为 null
            if(styleService.getById(dto.getStyleId()) == null){
                return ResponseResult.errorResult(AppHttpCodeEnum.SYSTEM_ERROR, "关联的款式不存在");
            }
        } else {
            if(styleService.getById(dto.getStyleId()) == null){
                return ResponseResult.errorResult(AppHttpCodeEnum.SYSTEM_ERROR, "关联的款式不存在");
            }
        }

        // 2. 构建查询条件查找现有记录
        LambdaQueryWrapper<FinishedGoodsStock> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(FinishedGoodsStock::getStyleId, dto.getStyleId())
                .eq(FinishedGoodsStock::getSizeSpec, dto.getSizeSpec())
                .eq(FinishedGoodsStock::getColorSpec, dto.getColorSpec());

        FinishedGoodsStock existingStock = getOne(wrapper);

        if (existingStock != null) {
            // --- 更新模式 ---
            existingStock.setQuantity(dto.getQuantity());
            if (dto.getWarningThreshold() != null) {
                existingStock.setWarningThreshold(dto.getWarningThreshold());
            }
            if (StringUtils.hasText(dto.getWarehouseLocation())) {
                existingStock.setWarehouseLocation(dto.getWarehouseLocation());
            }
            existingStock.setLastInTime(LocalDateTime.now());
            // updated_at 由数据库自动更新
            updateById(existingStock);
        } else {
            // --- 新增模式 ---
            FinishedGoodsStock newStock = new FinishedGoodsStock();
            newStock.setStyleId(dto.getStyleId());
            newStock.setSizeSpec(dto.getSizeSpec());
            newStock.setColorSpec(dto.getColorSpec());
            newStock.setQuantity(dto.getQuantity());
            newStock.setWarningThreshold(dto.getWarningThreshold());
            newStock.setWarehouseLocation(dto.getWarehouseLocation());
            newStock.setLastInTime(LocalDateTime.now());
            save(newStock);
        }

        return ResponseResult.okResult();
    }

    @Override
    @Transactional
    public ResponseResult deleteStock(Long stockId) {
        removeById(stockId);
        return ResponseResult.okResult();
    }

    @Override
    public ResponseResult getStockList(StockListDTO dto) {
        Page<FinishedGoodsStock> page = new Page<>(dto.getPageNum(), dto.getPageSize());
        LambdaQueryWrapper<FinishedGoodsStock> wrapper = new LambdaQueryWrapper<>();

        if (dto.getStyleId() != null) {
            wrapper.eq(FinishedGoodsStock::getStyleId, dto.getStyleId());
        }
        if (StringUtils.hasText(dto.getSizeSpec())) {
            wrapper.eq(FinishedGoodsStock::getSizeSpec, dto.getSizeSpec());
        }
        if (StringUtils.hasText(dto.getColorSpec())) {
            wrapper.eq(FinishedGoodsStock::getColorSpec, dto.getColorSpec());
        }

        // 【修正处】低库存预警筛选
        if (Boolean.TRUE.equals(dto.getLowStock())) {
            // 使用 apply 进行字段间比较
            wrapper.apply("quantity <= warning_threshold");
        }

        wrapper.orderByDesc(FinishedGoodsStock::getUpdatedAt);

        Page<FinishedGoodsStock> result = page(page, wrapper);

        // 如果有需要，可以在这里关联查询款式名称并组装 VO
        return ResponseResult.okResult(new PageVo(result.getRecords(), result.getTotal()));
    }
}