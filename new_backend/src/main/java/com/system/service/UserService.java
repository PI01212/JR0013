package com.system.service;

import com.system.dto.User.*;
import com.system.entity.ResponseResult;

import com.baomidou.mybatisplus.extension.service.IService;
import com.system.entity.User.User;


/**
 * 用户表(Users)表服务接口
 *
 * @author makejava
 * @since 2025-01-19 13:58:19
 */
public interface UserService extends IService<User> {

    ResponseResult register(UserRegisterDTO dto);

    ResponseResult login(UserLoginDTO request);

    ResponseResult changePassword( UserChangePwdDTO request);

    ResponseResult getUserList(UserListDTO userListDTO);

    ResponseResult getCurrentUserInfo(Long userId);

    ResponseResult updateCurrentUserInfo(Long userId, UserUpdateDTO dto);
}

