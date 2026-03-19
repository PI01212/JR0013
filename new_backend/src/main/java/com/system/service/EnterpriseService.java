package com.system.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.system.dto.Enterprise.AddEnterpriseDTO;
import com.system.dto.Enterprise.EnterpriseListDTO;
import com.system.dto.Enterprise.UpdateEnterpriseDTO;
import com.system.entity.ResponseResult;
import com.system.entity.User.Enterprise;



public interface EnterpriseService extends IService<Enterprise> {

    ResponseResult addEnterprise(AddEnterpriseDTO dto);

    ResponseResult deleteEnterprise(Long id);

    ResponseResult updateEnterprise(UpdateEnterpriseDTO dto);

    ResponseResult getEnterpriseDetail(Long id);

    ResponseResult getEnterpriseList(EnterpriseListDTO dto);
}