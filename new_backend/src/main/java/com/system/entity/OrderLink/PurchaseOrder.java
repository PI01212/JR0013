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
 * 原料采购订单实体类
 * 对应数据库表：order_purchase
 */
@SuppressWarnings("serial")
@Data
@AllArgsConstructor
@NoArgsConstructor
@TableName("order_purchase")
public class PurchaseOrder implements Serializable {

    /**
     * 采购订单ID (主键自增)
     */
    @TableId(type = IdType.AUTO)
    private Long purchaseOrderId;

    /**
     * 采购订单号 (唯一)
     */
    @TableField("purchase_order_no")
    private String purchaseOrderNo;

    /**
     * 采购员ID
     */
    @TableField("purchaser_user_id")
    private Long purchaserUserId;

    /**
     * 原料ID
     */
    @TableField("material_id")
    private Long materialId;

    /**
     * 采购数量
     */
    @TableField("quantity")
    private BigDecimal quantity;

    /**
     * 采购单价
     */
    @TableField("unit_price")
    private BigDecimal unitPrice;

    /**
     * 总金额
     */
    @TableField("total_amount")
    private BigDecimal totalAmount;

    /**
     * 供应商备注
     */
    @TableField("supplier_remark")
    private String supplierRemark;

    /**
     * 交付要求
     */
    @TableField("delivery_requirement")
    private String deliveryRequirement;

    /**
     * 期望到货日期
     */
    @TableField("expected_arrival_date")
    private LocalDate expectedArrivalDate;

    /**
     * 采购单状态
     * 枚举：PENDING_MATCH, MATCHED, COMPLETED
     */
    @TableField("status")
    private String status;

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