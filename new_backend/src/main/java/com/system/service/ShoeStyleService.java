package com.system.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.system.dto.prod.AddStyleDTO;
import com.system.dto.prod.StyleListDTO;
import com.system.dto.prod.UpdateStyleDTO;
import com.system.entity.ProductAndStock.ShoeStyle;
import com.system.entity.ResponseResult;

public interface ShoeStyleService extends IService<ShoeStyle> {
    ResponseResult addStyle(AddStyleDTO dto);

    ResponseResult updateStyle(UpdateStyleDTO dto);

    ResponseResult deleteStyle(Long id);

    ResponseResult getStyleList(StyleListDTO dto);
}
