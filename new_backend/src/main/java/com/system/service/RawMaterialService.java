package com.system.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.system.dto.raw.RawMaterialDTO;
import com.system.dto.raw.RawMaterialQueryDTO;
import com.system.entity.ProductAndStock.RawMaterial;
import com.system.entity.ResponseResult;

public interface RawMaterialService extends IService<RawMaterial> {
    ResponseResult saveMaterial(RawMaterialDTO dto);
    ResponseResult deleteMaterial(Long id);
    ResponseResult getMaterialList(RawMaterialQueryDTO dto);
}