package com.system.service.Impl;


import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.system.dto.prod.*;

import com.system.entity.ProductAndStock.FinishedGoodsStock;
import com.system.entity.ProductAndStock.ShoeStyle;
import com.system.entity.ResponseResult;
import com.system.enums.AppHttpCodeEnum;
import com.system.mapper.ShoeStyleMapper;
import com.system.service.ShoeStyleService;
import com.system.service.StockFinishedGoodsService; // 依赖库存服务
import com.system.utils.BeanCopyUtils;
import com.system.vo.PageVo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;

@Service
public class ShoeStyleServiceImpl extends ServiceImpl<ShoeStyleMapper, ShoeStyle> implements ShoeStyleService {

    @Autowired
    private StockFinishedGoodsService stockService; // 注入库存服务用于检查关联

    @Override
    @Transactional
    public ResponseResult addStyle(AddStyleDTO dto) {
        // 1. 校验编码唯一性
        LambdaQueryWrapper<ShoeStyle> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ShoeStyle::getStyleCode, dto.getStyleCode());
        if (count(wrapper) > 0) {
            return ResponseResult.errorResult(AppHttpCodeEnum.SYSTEM_ERROR, "款式编码已存在");
        }

        ShoeStyle style = BeanCopyUtils.copyBean(dto, ShoeStyle.class);
        save(style);
        return ResponseResult.okResult(style.getStyleId());
    }

    @Override
    @Transactional
    public ResponseResult updateStyle(UpdateStyleDTO dto) {
        ShoeStyle oldStyle = getById(dto.getStyleId());
        if (oldStyle == null) return ResponseResult.errorResult(AppHttpCodeEnum.SYSTEM_ERROR, "款式不存在");

        // 如果修改了编码，需再次校验唯一性（排除自己）
        if (dto.getStyleCode() != null && !dto.getStyleCode().equals(oldStyle.getStyleCode())) {
            LambdaQueryWrapper<ShoeStyle> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(ShoeStyle::getStyleCode, dto.getStyleCode());
            if (count(wrapper) > 0) {
                return ResponseResult.errorResult(AppHttpCodeEnum.SYSTEM_ERROR, "新款式编码已被占用");
            }
        }

        ShoeStyle updateEntity = BeanCopyUtils.copyBean(dto, ShoeStyle.class);
        updateById(updateEntity);
        return ResponseResult.okResult();
    }

    @Override
    @Transactional
    public ResponseResult deleteStyle(Long id) {
        // 【关键】检查是否有库存关联
        LambdaQueryWrapper<FinishedGoodsStock> stockWrapper = new LambdaQueryWrapper<>();
        stockWrapper.eq(FinishedGoodsStock::getStyleId, id);
        if (stockService.count(stockWrapper) > 0) {
            return ResponseResult.errorResult(AppHttpCodeEnum.SYSTEM_ERROR, "该款式下存在库存记录，无法删除，请先清理库存");
        }

        removeById(id);
        return ResponseResult.okResult();
    }

    @Override
    public ResponseResult getStyleList(StyleListDTO dto) {
        Page<ShoeStyle> page = new Page<>(dto.getPageNum(), dto.getPageSize());
        LambdaQueryWrapper<ShoeStyle> wrapper = new LambdaQueryWrapper<>();

        if (StringUtils.hasText(dto.getStyleName())) {
            wrapper.like(ShoeStyle::getStyleName, dto.getStyleName());
        }
        if (StringUtils.hasText(dto.getStyleCode())) {
            wrapper.eq(ShoeStyle::getStyleCode, dto.getStyleCode());
        }
        wrapper.orderByDesc(ShoeStyle::getCreatedAt);

        Page<ShoeStyle> result = page(page, wrapper);
        return ResponseResult.okResult(new PageVo(result.getRecords(), result.getTotal()));
    }

    // 获取详情略 (同通用模式)
}