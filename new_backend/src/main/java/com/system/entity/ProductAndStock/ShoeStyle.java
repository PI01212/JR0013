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
import java.time.LocalDateTime;

/**
 * 女鞋款式/SKU定义实体类
 * 对应数据库表：prod_shoe_style
 */
@SuppressWarnings("serial")
@Data
@AllArgsConstructor
@NoArgsConstructor
@TableName("prod_shoe_style")
public class ShoeStyle implements Serializable {

    /**
     * 款式ID (主键自增)
     */
    @TableId(type = IdType.AUTO)
    private Long styleId;

    /**
     * 款式名称
     */
    @TableField("style_name")
    private String styleName;

    /**
     * 款式编码 (唯一)
     */
    @TableField("style_code")
    private String styleCode;

    /**
     * 款式描述
     */
    @TableField("description")
    private String description;

    /**
     * 基准报价
     */
    @TableField("base_price")
    private BigDecimal basePrice;

    /**
     * 创建时间
     */
    @TableField("created_at")
    private LocalDateTime createdAt;
}