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

@SuppressWarnings("serial")
@Data
@AllArgsConstructor
@NoArgsConstructor
@TableName("user")
public class User implements Serializable {

    /**
     * 用户唯一标识
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 用户名（唯一，用于登录）
     */
    @TableField("username")
    private String username;

    /**
     * 用户昵称/真实姓名
     */
    @TableField("account")
    private String account;

    /**
     * 加密后的密码
     */
    @TableField("password_hash")
    private String passwordHash;

    /**
     * 邮箱地址
     */
    @TableField("email")
    private String email;

    /**
     * 个人地址
     */
    @TableField("address")
    private String address;

    /**
     * 头像URL
     */
    @TableField("avatar")
    private String avatar;

    /**
     * 手机号 (新增)
     */
    @TableField("phone")
    private String phone;

    /**
     * 角色
     * 枚举值：SUPERVISOR, PROCUREMENT, PRODUCTION, FOLLOW_UP
     */
    @TableField("role")
    private String role;

    /**
     * 所属企业ID (监管端可为 NULL)
     * 对应外键：fk_user_enterprise
     */
    @TableField("enterprise_id")
    private Long enterpriseId;

    /**
     * 是否激活：1是，0否
     */
    @TableField("is_active")
    private Integer isActive;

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