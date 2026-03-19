package com.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.system.entity.ProductAndStock.FinishedGoodsStock;
import org.apache.ibatis.annotations.Mapper;
import org.jsoup.Connection;
@Mapper
public interface StockFinishedGoodsMapper extends BaseMapper<FinishedGoodsStock> {
}
