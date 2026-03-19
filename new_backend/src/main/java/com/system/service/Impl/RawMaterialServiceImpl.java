package com.system.service.Impl;


import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.system.dto.raw.RawMaterialDTO;
import com.system.dto.raw.RawMaterialQueryDTO;
import com.system.entity.ProductAndStock.RawMaterial;
import com.system.entity.ProductAndStock.RawMaterialStock;
import com.system.entity.ResponseResult;
import com.system.enums.AppHttpCodeEnum;

import com.system.mapper.RawMaterialMapper;
import com.system.service.RawMaterialService;
import com.system.service.RawMaterialStockService;
import com.system.utils.BeanCopyUtils;
import com.system.vo.PageVo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy; // 防止循环依赖
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
public class RawMaterialServiceImpl extends ServiceImpl<RawMaterialMapper, RawMaterial> implements RawMaterialService {

    @Autowired
    @Lazy // 使用 @Lazy 解决与 StockService 的循环依赖
    private RawMaterialStockService stockService;

    @Override
    @Transactional
    public ResponseResult saveMaterial(RawMaterialDTO dto) {
        RawMaterial entity = BeanCopyUtils.copyBean(dto, RawMaterial.class);

        if (dto.getMaterialId() != null) {
            // 更新
            updateById(entity);
        } else {
            // 新增
            save(entity);
        }
        return ResponseResult.okResult(entity.getMaterialId());
    }

    @Override
    @Transactional
    public ResponseResult deleteMaterial(Long id) {
        // 【关键】检查是否有库存关联
        LambdaQueryWrapper<RawMaterialStock> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(RawMaterialStock::getMaterialId, id);

        if (stockService.count(wrapper) > 0) {
            return ResponseResult.errorResult(AppHttpCodeEnum.SYSTEM_ERROR, "该原料下存在库存记录，无法删除，请先清理库存");
        }

        removeById(id);
        return ResponseResult.okResult();
    }

    @Override
    public ResponseResult getMaterialList(RawMaterialQueryDTO dto) {
        Page<RawMaterial> page = new Page<>(dto.getPageNum(), dto.getPageSize());
        LambdaQueryWrapper<RawMaterial> wrapper = new LambdaQueryWrapper<>();

        if (StringUtils.hasText(dto.getMaterialName())) {
            wrapper.like(RawMaterial::getMaterialName, dto.getMaterialName());
        }
        if (StringUtils.hasText(dto.getCategory())) {
            wrapper.eq(RawMaterial::getCategory, dto.getCategory());
        }
        wrapper.orderByDesc(RawMaterial::getMaterialId);

        Page<RawMaterial> result = page(page, wrapper);
        return ResponseResult.okResult(new PageVo(result.getRecords(), result.getTotal()));
    }
}