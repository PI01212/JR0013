package com.system.entity.ProductAndStock;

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
 * 原料库存实体类
 * 对应数据库表：stock_raw_material
 */
@SuppressWarnings("serial")
@Data
@AllArgsConstructor
@NoArgsConstructor
@TableName("stock_raw_material")
public class RawMaterialStock implements Serializable {

    /**
     * 库存ID (主键自增)
     */
    @TableId(type = IdType.AUTO)
    private Long stockId;

    /**
     * 关联原料ID
     */
    @TableField("material_id")
    private Long materialId;

    /**
     * 批次号
     */
    @TableField("batch_no")
    private String batchNo;

    /**
     * 库存数量 (支持小数)
     */
    @TableField("quantity")
    private BigDecimal quantity;

    /**
     * 入库单价
     */
    @TableField("unit_price")
    private BigDecimal unitPrice;

    /**
     * 预警阈值
     */
    @TableField("warning_threshold")
    private BigDecimal warningThreshold;

    /**
     * 入库日期 (仅日期，不含时间)
     */
    @TableField("storage_date")
    private LocalDate storageDate;

    /**
     * 供应商企业ID
     */
    @TableField("supplier_enterprise_id")
    private Long supplierEnterpriseId;

    /**
     * 更新时间
     */
    @TableField("updated_at")
    private LocalDateTime updatedAt;
}