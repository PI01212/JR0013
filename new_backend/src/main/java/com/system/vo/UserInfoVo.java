// com.system.vo.UserInfoVo.java (示例，确保字段与 User 实体对应)
package com.system.vo;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class UserInfoVo {
    private Long id;
    private String username;
    private String account;
    private String email;
    private String phone;
    private String address;
    private String avatar;
    private String role;
    private Long enterpriseId;
    private LocalDateTime createdAt;
}