package com.system.controller;

import com.system.annotation.RequireAuth;
import com.system.dto.User.*;
import com.system.entity.ResponseResult;
import com.system.entity.User.User;
import com.system.enums.AppHttpCodeEnum;
import com.system.service.UserService;
import com.system.utils.AuthUtils;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/user")
@Validated
public class UserController {
    @Autowired
    private UserService userService;
    /**
     * 获取当前登录用户的个人信息
     * 路径：GET /user/info
     */
    @GetMapping("/info")
    @RequireAuth
    public ResponseResult getCurrentUserInfo() {
        Long userId = AuthUtils.getCurrentUserId();
        if (userId == null) {
            return ResponseResult.errorResult(AppHttpCodeEnum.NEED_LOGIN);
        }
        return userService.getCurrentUserInfo(userId);
    }
    /**
     * 更新当前登录用户的个人信息
     * 路径：PUT /user/info
     */
    @PutMapping("/info")
    @RequireAuth
    public ResponseResult updateCurrentUserInfo(@RequestBody @Valid UserUpdateDTO dto) {
        Long userId = AuthUtils.getCurrentUserId();
        if (userId == null) {
            return ResponseResult.errorResult(AppHttpCodeEnum.NEED_LOGIN);
        }

        // 额外校验：防止用户试图通过 DTO hack 角色或企业ID
        // 虽然 DTO 中没有这些字段，但这是一个良好的安全习惯说明
        // DTO 中只包含了 account, email, phone, address, avatar

        return userService.updateCurrentUserInfo(userId, dto);
    }
    @PostMapping("/register")
    public ResponseResult register(@RequestBody @Valid UserRegisterDTO request) {
        // 调用新的带角色校验的注册逻辑
        // 注意：您需要在 UserService 接口中添加 registerWithRole 方法，或者直接在这里调用 service 的实现逻辑
        return userService.register(request);
    }

    @PostMapping("/login") // 建议统一用 /login，不要分 register/login 路径太散
    public ResponseResult login(@RequestBody @Valid UserLoginDTO request) {
        return userService.login(request);
    }

    @PostMapping("/changePassword")
    @RequireAuth // 确保用户已登录
    public ResponseResult changePassword(@RequestHeader("Authorization") String authHeader,
                                         @RequestBody @Valid UserChangePwdDTO request) {
        Long userId  = AuthUtils.getCurrentUserId();
        if (userId == null) {
            return ResponseResult.errorResult(AppHttpCodeEnum.NEED_LOGIN);
        }
        request.setId(userId); // 强制使用 Token 中的 ID

        return userService.changePassword(request);
    }

    @GetMapping("/list-simple")
    public ResponseResult getSimpleStudentList() {
        List<User> lists = userService.list();
        // 可以只返回必要字段，如 id, name, number
        return ResponseResult.okResult(lists);
    }

}
