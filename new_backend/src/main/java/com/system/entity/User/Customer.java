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
 * 客户信息实体类
 * 对应数据库表：biz_customer
 * 描述：跟单端管理的下游客户
 */
@SuppressWarnings("serial")
@Data
@AllArgsConstructor
@NoArgsConstructor
@TableName("biz_customer")
public class Customer implements Serializable {

    /**
     * 客户唯一标识 (主键自增)
     */
    @TableId(type = IdType.AUTO)
    private Long customerId;

    /**
     * 客户名称
     */
    @TableField("customer_name")
    private String customerName;

    /**
     * 联系方式
     */
    @TableField("contact_info")
    private String contactInfo;

    /**
     * 合作品类
     */
    @TableField("cooperation_category")
    private String cooperationCategory;

    /**
     * 需求偏好标签 (多个标签可用逗号分隔或JSON存储)
     */
    @TableField("preference_tags")
    private String preferenceTags;

    /**
     * 客户分级
     * 数据库枚举：PREMIUM (优质), NORMAL (普通)
     */
    @TableField("level")
    private String level;

    /**
     * 负责跟进的跟单员ID
     * 关联 user 表 id
     */
    @TableField("follower_user_id")
    private Long followerUserId;

    /**
     * 创建时间
     */
    @TableField("created_at")
    private LocalDateTime createdAt;
}