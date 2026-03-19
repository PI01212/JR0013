package com.system.entity.OrderLink;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 生产订单实体类
 * 对应数据库表：order_production
 */
@SuppressWarnings("serial")
@Data
@AllArgsConstructor
@NoArgsConstructor
@TableName("order_production")
public class ProductionOrder implements Serializable {

    /**
     * 生产订单ID (主键自增)
     */
    @TableId(type = IdType.AUTO)
    private Long prodOrderId;

    /**
     * 生产订单号 (唯一)
     */
    @TableField("prod_order_no")
    private String prodOrderNo;

    /**
     * 关联的销售订单ID
     */
    @TableField("sales_order_id")
    private Long salesOrderId;

    /**
     * 生产负责人ID
     */
    @TableField("producer_user_id")
    private Long producerUserId;

    /**
     * 款式ID
     */
    @TableField("style_id")
    private Long styleId;

    /**
     * 生产数量
     */
    @TableField("quantity")
    private Integer quantity;

    /**
     * 计划开始日期
     */
    @TableField("plan_start_date")
    private LocalDate planStartDate;

    /**
     * 计划结束日期
     */
    @TableField("plan_end_date")
    private LocalDate planEndDate;

    /**
     * 实际开始日期
     */
    @TableField("actual_start_date")
    private LocalDate actualStartDate;

    /**
     * 实际结束日期
     */
    @TableField("actual_end_date")
    private LocalDate actualEndDate;

    /**
     * 生产状态
     * 枚举：PENDING, IN_PROGRESS, FINISHED, DELIVERED
     */
    @TableField("status")
    private String status;

    /**
     * 物流单号
     */
    @TableField("delivery_logistics_no")
    private String deliveryLogisticsNo;

    /**
     * 物流方式
     */
    @TableField("delivery_method")
    private String deliveryMethod;

    /**
     * 是否签收 (0:否, 1:是)
     */
    @TableField("is_signed")
    private Integer isSigned;

    /**
     * 创建时间
     */
    @TableField("created_at")
    private LocalDateTime createdAt;
}