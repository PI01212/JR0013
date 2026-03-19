package com.system.service.Impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

import com.system.dto.Log.OperationLogQueryDTO;
import com.system.entity.Log.OperationLog;
import com.system.entity.ResponseResult;
import com.system.mapper.OperationLogMapper;
import com.system.service.OperationLogService;
import com.system.vo.PageVo;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;

@Service
public class OperationLogServiceImpl extends ServiceImpl<OperationLogMapper, OperationLog> implements OperationLogService {

    @Override
    public ResponseResult getLogList(OperationLogQueryDTO dto) {
        Page<OperationLog> page = new Page<>(dto.getPageNum(), dto.getPageSize());
        LambdaQueryWrapper<OperationLog> wrapper = new LambdaQueryWrapper<>();

        // 1. 业务类型过滤
        if (StringUtils.hasText(dto.getBusinessType())) {
            wrapper.eq(OperationLog::getBusinessType, dto.getBusinessType());
        }

        // 2. 业务ID过滤 (通常与类型一起用)
        if (dto.getBusinessId() != null) {
            wrapper.eq(OperationLog::getBusinessId, dto.getBusinessId());
        }

        // 3. 操作人过滤
        if (dto.getOperatorUserId() != null) {
            wrapper.eq(OperationLog::getOperatorUserId, dto.getOperatorUserId());
        }

        // 4. 动作类型过滤
        if (StringUtils.hasText(dto.getActionType())) {
            wrapper.eq(OperationLog::getActionType, dto.getActionType());
        }

        // 5. 时间范围过滤
        if (dto.getStartTime() != null) {
            wrapper.ge(OperationLog::getOperationTime, dto.getStartTime());
        }
        if (dto.getEndTime() != null) {
            wrapper.le(OperationLog::getOperationTime, dto.getEndTime());
        }

        // 6. 排序
        // 默认正序 (ASC) 以展示时间轴，若指定 DESC 则最新在前
        if ("DESC".equalsIgnoreCase(dto.getSortOrder())) {
            wrapper.orderByDesc(OperationLog::getOperationTime);
        } else {
            wrapper.orderByAsc(OperationLog::getOperationTime);
        }

        Page<OperationLog> result = page(page, wrapper);

        return ResponseResult.okResult(new PageVo(result.getRecords(), result.getTotal()));
    }

    @Override
    public ResponseResult getBusinessTimeline(String businessType, Long businessId) {
        if (!StringUtils.hasText(businessType) || businessId == null) {
            return ResponseResult.errorResult(400, "业务类型和ID不能为空");
        }

        LambdaQueryWrapper<OperationLog> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(OperationLog::getBusinessType, businessType)
                .eq(OperationLog::getBusinessId, businessId)
                .orderByAsc(OperationLog::getOperationTime); // 强制正序

        List<OperationLog> logs = list(wrapper);
        return ResponseResult.okResult(logs);
    }
}