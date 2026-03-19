package com.system.entity.ProductAndStock;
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
 * 成品女鞋库存实体类
 * 对应数据库表：stock_finished_goods
 */
@SuppressWarnings("serial")
@Data
@AllArgsConstructor
@NoArgsConstructor
@TableName("stock_finished_goods")
public class FinishedGoodsStock implements Serializable {

    /**
     * 库存ID (主键自增)
     */
    @TableId(type = IdType.AUTO)
    private Long stockId;

    /**
     * 关联款式ID
     */
    @TableField("style_id")
    private Long styleId;

    /**
     * 尺码规格 (如：37, 38)
     */
    @TableField("size_spec")
    private String sizeSpec;

    /**
     * 颜色规格 (如：黑色，红色)
     */
    @TableField("color_spec")
    private String colorSpec;

    /**
     * 当前库存数量
     */
    @TableField("quantity")
    private Integer quantity;

    /**
     * 预警阈值 (低于此数量触发预警)
     */
    @TableField("warning_threshold")
    private Integer warningThreshold;

    /**
     * 库位
     */
    @TableField("warehouse_location")
    private String warehouseLocation;

    /**
     * 最近入库时间
     */
    @TableField("last_in_time")
    private LocalDateTime lastInTime;

    /**
     * 更新时间
     */
    @TableField("updated_at")
    private LocalDateTime updatedAt;
}