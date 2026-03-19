package com.system.entity.OrderLink;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 女鞋销售订单实体类
 * 对应数据库表：order_sales
 */
@SuppressWarnings("serial")
@Data
@AllArgsConstructor
@NoArgsConstructor
@TableName("order_sales")
public class SalesOrder implements Serializable {

    /**
     * 销售订单ID (主键自增)
     */
    @TableId(type = IdType.AUTO)
    private Long salesOrderId;

    /**
     * 销售订单号 (唯一)
     */
    @TableField("order_no")
    private String orderNo;

    /**
     * 客户ID
     */
    @TableField("customer_id")
    private Long customerId;

    /**
     * 跟单员ID (负责人)
     */
    @TableField("follower_user_id")
    private Long followerUserId;

    /**
     * 款式ID
     */
    @TableField("style_id")
    private Long styleId;

    /**
     * 尺码规格
     */
    @TableField("size_spec")
    private String sizeSpec;

    /**
     * 颜色规格
     */
    @TableField("color_spec")
    private String colorSpec;

    /**
     * 订购数量
     */
    @TableField("quantity")
    private Integer quantity;

    /**
     * 单价
     */
    @TableField("unit_price")
    private BigDecimal unitPrice;

    /**
     * 总金额
     */
    @TableField("total_amount")
    private BigDecimal totalAmount;

    /**
     * 交付要求
     */
    @TableField("delivery_requirement")
    private String deliveryRequirement;

    /**
     * 期望交付日期
     */
    @TableField("expected_delivery_date")
    private LocalDate expectedDeliveryDate;

    /**
     * 订单状态
     * 枚举：PENDING_PROD, IN_PROD, DELIVERED, COMPLETED, CANCELLED
     */
    @TableField("status")
    private String status;

    /**
     * 绑定的生产端对接人ID
     */
    @TableField("producer_user_id")
    private Long producerUserId;

    /**
     * 创建时间
     */
    @TableField("created_at")
    private LocalDateTime createdAt;

    /**
     * 完成时间
     */
    @TableField("completed_at")
    private LocalDateTime completedAt;
}