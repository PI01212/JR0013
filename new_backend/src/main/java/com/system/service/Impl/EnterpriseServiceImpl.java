package com.system.service.Impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.system.dto.Enterprise.*;

import com.system.entity.ResponseResult;
import com.system.entity.User.Enterprise;
import com.system.enums.AppHttpCodeEnum;
import com.system.mapper.EnterpriseMapper;
import com.system.service.EnterpriseService;
import com.system.utils.BeanCopyUtils;
import com.system.vo.PageVo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;

@Service
public class EnterpriseServiceImpl extends ServiceImpl<EnterpriseMapper, Enterprise> implements EnterpriseService {

    @Autowired
    private EnterpriseMapper enterpriseMapper;

    @Override
    @Transactional
    public ResponseResult addEnterprise(AddEnterpriseDTO dto) {
        // 1. 校验统一社会信用代码是否已存在
        LambdaQueryWrapper<Enterprise> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Enterprise::getUnifiedSocialCreditCode, dto.getUnifiedSocialCreditCode());
        Enterprise exist = enterpriseMapper.selectOne(queryWrapper);
        if (exist != null) {
            return ResponseResult.errorResult(AppHttpCodeEnum.SYSTEM_ERROR, "该统一社会信用代码已注册");
        }

        // 2. 转换 DTO 到 Entity
        Enterprise enterprise = BeanCopyUtils.copyBean(dto, Enterprise.class);

        // 3. 初始化默认值
        if (enterprise.getStatus() == null) {
            enterprise.setStatus(3); // 默认为待审核
        }
        if (enterprise.getQualityScore() == null) {
            enterprise.setQualityScore(100);
        }

        // 4. 插入数据库
        boolean saveSuccess = save(enterprise);
        if (saveSuccess) {
            return ResponseResult.okResult(enterprise.getEnterpriseId());
        } else {
            return ResponseResult.errorResult(AppHttpCodeEnum.SYSTEM_ERROR, "新增失败");
        }
    }

    @Override
    @Transactional
    public ResponseResult deleteEnterprise(Long id) {
        // 检查是否存在
        Enterprise enterprise = getById(id);
        if (enterprise == null) {
            return ResponseResult.errorResult(AppHttpCodeEnum.SYSTEM_ERROR, "企业不存在");
        }

        // 【重要】：实际生产中建议改为软删除，例如更新 status = 2 (异常) 或增加 is_deleted 字段
        // 这里演示物理删除
        boolean removeSuccess = removeById(id);
        if (removeSuccess) {
            return ResponseResult.okResult();
        } else {
            return ResponseResult.errorResult(AppHttpCodeEnum.SYSTEM_ERROR, "删除失败");
        }
    }

    @Override
    @Transactional
    public ResponseResult updateEnterprise(UpdateEnterpriseDTO dto) {
        // 1. 检查企业是否存在
        Enterprise oldEnterprise = getById(dto.getEnterpriseId());
        if (oldEnterprise == null) {
            return ResponseResult.errorResult(AppHttpCodeEnum.SYSTEM_ERROR, "企业不存在");
        }

        // 2. 如果修改了统一社会信用代码，需校验新代码是否被其他企业占用
        if (StringUtils.hasText(dto.getUnifiedSocialCreditCode())) {
            if (!dto.getUnifiedSocialCreditCode().equals(oldEnterprise.getUnifiedSocialCreditCode())) {
                LambdaQueryWrapper<Enterprise> queryWrapper = new LambdaQueryWrapper<>();
                queryWrapper.eq(Enterprise::getUnifiedSocialCreditCode, dto.getUnifiedSocialCreditCode());
                Enterprise exist = enterpriseMapper.selectOne(queryWrapper);
                if (exist != null) {
                    return ResponseResult.errorResult(AppHttpCodeEnum.SYSTEM_ERROR, "新的统一社会信用代码已被其他企业使用");
                }
            }
        }

        // 3. 拷贝属性 (注意：不要直接 copy id，防止被篡改，虽然 DTO 里有 id 用于定位)
        Enterprise updateEntity = BeanCopyUtils.copyBean(dto, Enterprise.class);

        // 4. 执行更新
        boolean updateSuccess = updateById(updateEntity);
        if (updateSuccess) {
            return ResponseResult.okResult();
        } else {
            return ResponseResult.errorResult(AppHttpCodeEnum.SYSTEM_ERROR, "更新失败");
        }
    }

    @Override
    public ResponseResult getEnterpriseDetail(Long id) {
        Enterprise enterprise = getById(id);
        if (enterprise == null) {
            return ResponseResult.errorResult(AppHttpCodeEnum.SYSTEM_ERROR, "企业不存在");
        }
        return ResponseResult.okResult(enterprise);
    }

    @Override
    public ResponseResult getEnterpriseList(EnterpriseListDTO dto) {
        Integer currentPage = dto.getPageNum() != null ? dto.getPageNum() : 1;
        Integer pageSize = dto.getPageSize() != null ? dto.getPageSize() : 10;

        Page<Enterprise> page = new Page<>(currentPage, pageSize);
        LambdaQueryWrapper<Enterprise> queryWrapper = new LambdaQueryWrapper<>();

        // 动态构建查询条件
        if (StringUtils.hasText(dto.getEnterpriseName())) {
            queryWrapper.like(Enterprise::getEnterpriseName, dto.getEnterpriseName());
        }
        if (StringUtils.hasText(dto.getEnterpriseType())) {
            queryWrapper.eq(Enterprise::getEnterpriseType, dto.getEnterpriseType());
        }
        if (dto.getStatus() != null) {
            queryWrapper.eq(Enterprise::getStatus, dto.getStatus());
        }
        if (StringUtils.hasText(dto.getContactPhone())) {
            queryWrapper.like(Enterprise::getContactPhone, dto.getContactPhone());
        }

        // 默认按创建时间倒序
        queryWrapper.orderByDesc(Enterprise::getCreatedAt);

        // 执行分页查询
        Page<Enterprise> resultPage = page(page, queryWrapper);

        // 封装返回结果
        List<Enterprise> records = resultPage.getRecords();
        PageVo pageVo = new PageVo(records, resultPage.getTotal());

        return ResponseResult.okResult(pageVo);
    }
}