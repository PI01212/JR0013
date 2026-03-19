package com.system.entity.Log;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 全流程操作日志实体类
 * 对应数据库表：sys_operation_log
 * 描述：记录订单及工单的关键操作与状态变更
 */
@SuppressWarnings("serial")
@Data
@AllArgsConstructor
@NoArgsConstructor
@TableName("sys_operation_log")
public class OperationLog implements Serializable {

    /**
     * 日志ID (主键自增)
     */
    @TableId(type = IdType.AUTO)
    private Long logId;

    /**
     * 业务类型
     * 枚举：SALES_ORDER(销售订单), PROD_ORDER(生产订单),
     *       PURCHASE_ORDER(采购订单), WORK_ORDER(监管工单)
     */
    @TableField("business_type")
    private String businessType;

    /**
     * 关联的业务ID
     * 根据 business_type 不同，对应不同表的主键 (如 sales_order_id, prod_order_id 等)
     */
    @TableField("business_id")
    private Long businessId;

    /**
     * 操作人ID
     */
    @TableField("operator_user_id")
    private Long operatorUserId;

    /**
     * 动作类型
     * 例如：CREATE, UPDATE_STATUS, SUBMIT_EVIDENCE, AUDIT_PASS, CANCEL 等
     */
    @TableField("action_type")
    private String actionType;

    /**
     * 操作前状态
     * 仅在状态变更时记录
     */
    @TableField("old_status")
    private String oldStatus;

    /**
     * 操作后状态
     * 仅在状态变更时记录
     */
    @TableField("new_status")
    private String newStatus;

    /**
     * 备注信息
     * 可记录具体的修改内容、驳回原因等详细信息
     */
    @TableField("remark")
    private String remark;

    /**
     * 操作时间
     */
    @TableField("operation_time")
    private LocalDateTime operationTime;
}