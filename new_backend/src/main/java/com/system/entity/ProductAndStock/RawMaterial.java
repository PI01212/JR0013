package com.system.entity.ProductAndStock;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * 原料基础信息实体类
 * 对应数据库表：prod_raw_material
 */
@SuppressWarnings("serial")
@Data
@AllArgsConstructor
@NoArgsConstructor
@TableName("prod_raw_material")
public class RawMaterial implements Serializable {

    /**
     * 原料ID (主键自增)
     */
    @TableId(type = IdType.AUTO)
    private Long materialId;

    /**
     * 原料名称 (如：牛皮，橡胶底)
     */
    @TableField("material_name")
    private String materialName;

    /**
     * 原料品类
     */
    @TableField("category")
    private String category;

    /**
     * 计量单位 (如：米，千克，双)
     */
    @TableField("unit")
    private String unit;

    /**
     * 规格标准
     */
    @TableField("spec_standard")
    private String specStandard;
}