package com.system.entity.User;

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
 * 企业信息实体类
 * 对应数据库表：sys_enterprise
 */
@SuppressWarnings("serial")
@Data
@AllArgsConstructor
@NoArgsConstructor
@TableName("sys_enterprise")
public class Enterprise implements Serializable {

    /**
     * 企业唯一标识 (主键自增)
     */
    @TableId(type = IdType.AUTO)
    private Long enterpriseId;

    /**
     * 企业名称
     */
    @TableField("enterprise_name")
    private String enterpriseName;

    /**
     * 统一社会信用代码 (唯一)
     */
    @TableField("unified_social_credit_code")
    private String unifiedSocialCreditCode;

    /**
     * 企业类型
     * 枚举值：PROCUREMENT(采购), PRODUCTION(生产), FOLLOW_UP(跟单)
     */
    @TableField("enterprise_type")
    private String enterpriseType;

    /**
     * 地址
     */
    @TableField("address")
    private String address;

    /**
     * 联系人
     */
    @TableField("contact_person")
    private String contactPerson;

    /**
     * 联系电话
     */
    @TableField("contact_phone")
    private String contactPhone;

    /**
     * 主营品类
     */
    @TableField("main_category")
    private String mainCategory;

    /**
     * 状态
     * 1:正常, 2:异常(限制操作), 3:待审核
     */
    @TableField("status")
    private Integer status;

    /**
     * 合作质量评分 (默认 100)
     */
    @TableField("quality_score")
    private Integer qualityScore;

    /**
     * 创建时间
     */
    @TableField("created_at")
    private LocalDateTime createdAt;

    /**
     * 更新时间
     */
    @TableField("updated_at")
    private LocalDateTime updatedAt;
}