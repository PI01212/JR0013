package com.system.dto.User;

import com.baomidou.mybatisplus.annotation.TableField;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class UserRegisterDTO {

    @NotBlank(message = "用户名不能为空")
    @Pattern(regexp = "^\\S{5,16}$", message = "用户名长度为5-16位，不能包含空格")
    private String username;

    @NotBlank(message = "账号不能为空")
    @Pattern(regexp = "^\\S{2,10}$", message = "昵称长度为2-10位，不能包含空格")
    private String account;

    @NotBlank(message = "密码不能为空")
    @Pattern(regexp = "^\\S{5,16}$", message = "密码长度为5-16位，不能包含空格")
    private String password;
    /**
     * 角色
     * 枚举值：SUPERVISOR, PROCUREMENT, PRODUCTION, FOLLOW_UP
     */
    private String role;

    /**
     * 所属企业ID (监管端可为 NULL)
     * 对应外键：fk_user_enterprise
     */
    private Long enterpriseId;
}
