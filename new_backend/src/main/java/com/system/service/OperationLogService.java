package com.system.service;

import com.baomidou.mybatisplus.extension.service.IService;

import com.system.dto.Log.OperationLogQueryDTO;
import com.system.entity.Log.OperationLog;
import com.system.entity.ResponseResult;

public interface OperationLogService extends IService<OperationLog> {
    /**
     * 获取操作日志列表
     * @param dto 查询条件
     * @return 分页结果
     */
    ResponseResult getLogList(OperationLogQueryDTO dto);

    /**
     * 获取某条业务的完整流转时间轴 (便捷方法)
     * @param businessType 业务类型
     * @param businessId 业务ID
     * @return 列表 (按时间正序)
     */
    ResponseResult getBusinessTimeline(String businessType, Long businessId);
}