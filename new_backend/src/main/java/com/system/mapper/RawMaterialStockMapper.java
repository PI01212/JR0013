package com.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.system.entity.ProductAndStock.RawMaterialStock;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface RawMaterialStockMapper extends BaseMapper<RawMaterialStock> {
}
