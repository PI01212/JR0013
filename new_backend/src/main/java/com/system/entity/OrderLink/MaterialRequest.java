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
 * 原料需求提报实体类
 * 对应数据库表：order_material_request
 */
@SuppressWarnings("serial")
@Data
@AllArgsConstructor
@NoArgsConstructor
@TableName("order_material_request")
public class MaterialRequest implements Serializable {

    /**
     * 需求单ID (主键自增)
     */
    @TableId(type = IdType.AUTO)
    private Long requestId;

    /**
     * 需求单号 (唯一)
     */
    @TableField("request_no")
    private String requestNo;

    /**
     * 关联的生产订单ID
     */
    @TableField("prod_order_id")
    private Long prodOrderId;

    /**
     * 提报人ID
     */
    @TableField("requester_user_id")
    private Long requesterUserId;

    /**
     * 原料ID
     */
    @TableField("material_id")
    private Long materialId;

    /**
     * 需求数量
     */
    @TableField("required_quantity")
    private BigDecimal requiredQuantity;

    /**
     * 需求日期
     */
    @TableField("required_date")
    private LocalDate requiredDate;

    /**
     * 需求单状态
     * 枚举：PENDING_MATCH, MATCHED, ARRIVED, CANCELLED
     */
    @TableField("status")
    private String status;

    /**
     * 关联的采购订单ID (匹配成功后填充)
     */
    @TableField("matched_purchase_order_id")
    private Long matchedPurchaseOrderId;

    /**
     * 备注
     */
    @TableField("remark")
    private String remark;

    /**
     * 创建时间
     */
    @TableField("created_at")
    private LocalDateTime createdAt;
}