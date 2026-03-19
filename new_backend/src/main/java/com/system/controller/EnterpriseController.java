package com.system.controller;

import com.system.annotation.RequireAuth;
import com.system.dto.Enterprise.*;
import com.system.entity.ResponseResult;
import com.system.service.EnterpriseService;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/enterprise")
public class EnterpriseController {

    @Autowired
    private EnterpriseService enterpriseService;

    /**
     * 新增企业
     */
    @PostMapping("/add")
    @RequireAuth
    public ResponseResult add(@RequestBody @Valid AddEnterpriseDTO dto) {
        try {
            return enterpriseService.addEnterprise(dto);
        } catch (Exception e) {
            log.error("新增企业失败", e);
            return ResponseResult.errorResult(com.system.enums.AppHttpCodeEnum.SYSTEM_ERROR);
        }
    }

    /**
     * 删除企业 (物理删除，建议生产环境改为软删除)
     */
    @DeleteMapping("/delete/{id}")
    @RequireAuth
    public ResponseResult delete(@PathVariable Long id) {
        try {
            return enterpriseService.deleteEnterprise(id);
        } catch (Exception e) {
            log.error("删除企业失败", e);
            return ResponseResult.errorResult(com.system.enums.AppHttpCodeEnum.SYSTEM_ERROR);
        }
    }

    /**
     * 修改企业信息
     */
    @PutMapping("/update")
    @RequireAuth
    public ResponseResult update(@RequestBody @Valid UpdateEnterpriseDTO dto) {
        try {
            return enterpriseService.updateEnterprise(dto);
        } catch (Exception e) {
            log.error("修改企业失败", e);
            return ResponseResult.errorResult(com.system.enums.AppHttpCodeEnum.SYSTEM_ERROR);
        }
    }

    /**
     * 获取企业详情
     */
    @GetMapping("/detail/{id}")
    @RequireAuth
    public ResponseResult getDetail(@PathVariable Long id) {
        try {
            return enterpriseService.getEnterpriseDetail(id);
        } catch (Exception e) {
            log.error("获取企业详情失败", e);
            return ResponseResult.errorResult(com.system.enums.AppHttpCodeEnum.SYSTEM_ERROR);
        }
    }

    /**
     * 获取企业列表 (分页 + 筛选)
     */
    @PostMapping("/list")
    @RequireAuth
    public ResponseResult getList(@RequestBody EnterpriseListDTO dto) {
        try {
            return enterpriseService.getEnterpriseList(dto);
        } catch (Exception e) {
            log.error("获取企业列表失败", e);
            return ResponseResult.errorResult(com.system.enums.AppHttpCodeEnum.SYSTEM_ERROR);
        }
    }
}