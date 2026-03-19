package com.system.dto.User;

import lombok.Data;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Size;

/**
 * 更新用户信息 DTO
 */
@Data
public class UserUpdateDTO {

    /**
     * 用户昵称/真实姓名
     */
    @Size(max = 50, message = "昵称长度不能超过50")
    private String account;

    /**
     * 邮箱地址
     */
    @Email(message = "邮箱格式不正确")
    private String email;

    /**
     * 手机号
     */
    private String phone;

    /**
     * 个人地址
     */
    @Size(max = 255, message = "地址长度不能超过255")
    private String address;

    /**
     * 头像URL
     */
    private String avatar;

    // 注意：不允许通过此接口修改 role, enterprise_id, username, password
}