package com.system.entity.Work;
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
 * 监管工单实体类
 * 对应数据库表：work_order
 */
@SuppressWarnings("serial")
@Data
@AllArgsConstructor
@NoArgsConstructor
@TableName("work_order")
public class WorkOrder implements Serializable {

    /**
     * 工单ID (主键自增)
     */
    @TableId(type = IdType.AUTO)
    private Long workOrderId;

    /**
     * 工单编号 (唯一)
     */
    @TableField("wo_no")
    private String woNo;

    /**
     * 工单标题
     */
    @TableField("title")
    private String title;

    /**
     * 工单类型
     * 枚举：SALES_CHECK(销售检查), PROD_CHECK(生产检查), PROCUREMENT_CHECK(采购检查),
     *       DATA_REPORT(数据汇报), RECTIFICATION(整改通知)
     */
    @TableField("type")
    private String type;

    /**
     * 监管发起人ID
     */
    @TableField("issuer_user_id")
    private Long issuerUserId;

    /**
     * 目标企业ID (被检查/被指派的企业)
     */
    @TableField("target_enterprise_id")
    private Long targetEnterpriseId;

    /**
     * 目标具体负责人ID (被指派的具体执行人)
     */
    @TableField("target_user_id")
    private Long targetUserId;

    /**
     * 关联的业务订单ID
     * 根据 type 不同，可能关联 sales_order_id, prod_order_id 等
     */
    @TableField("related_business_id")
    private Long relatedBusinessId;

    /**
     * 工单详细内容
     */
    @TableField("content_detail")
    private String contentDetail;

    /**
     * 截止时间
     */
    @TableField("deadline")
    private LocalDateTime deadline;

    /**
     * 工单状态
     * 枚举：PENDING_RECEIVE(待接收), PROCESSING(处理中), PENDING_AUDIT(待审核),
     *       COMPLETED(已完成), REJECTED(已驳回)
     */
    @TableField("status")
    private String status;

    /**
     * 驳回原因 (当状态为 REJECTED 时填写)
     */
    @TableField("reject_reason")
    private String rejectReason;

    /**
     * 审核人ID
     */
    @TableField("audit_user_id")
    private Long auditUserId;

    /**
     * 审核时间
     */
    @TableField("audit_time")
    private LocalDateTime auditTime;

    /**
     * 创建时间
     */
    @TableField("created_at")
    private LocalDateTime createdAt;
}