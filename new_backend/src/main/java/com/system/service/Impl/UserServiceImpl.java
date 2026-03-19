package com.system.service.Impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.system.dto.User.*;
import com.system.entity.ResponseResult;
import com.system.entity.User.User;
import com.system.enums.AppHttpCodeEnum;
import com.system.mapper.UserMapper;
import com.system.service.UserService;
import com.system.utils.BeanCopyUtils;
import com.system.utils.JwtUtil;
import com.system.utils.Md5Util;
import com.system.utils.RedisCache;
import com.system.vo.PageVo;
import com.system.vo.UserInfoVo;
import com.system.vo.UserLoginVo;
import com.system.vo.UserVo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.Arrays;
import java.util.List;
import java.util.Objects;


/**
 * 用户表(Users)表服务实现类
 *
 */
@Service("userService")
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {
    @Autowired
    private UserMapper userMapper;
    @Autowired
    private RedisCache redisCache;
    @Autowired
    private JwtUtil jwtUtil;
    // 定义系统允许的合法角色列表
    private static final List<String> VALID_ROLES = Arrays.asList(
            "SUPERVISOR", "PROCUREMENT", "PRODUCTION", "FOLLOW_UP", "ADMIN"
    );
    @Override
    public ResponseResult getCurrentUserInfo(Long userId) {
        if (userId == null) {
            return ResponseResult.errorResult(AppHttpCodeEnum.NEED_LOGIN);
        }

        // 1. 尝试从 Redis 获取 (可选优化，如果登录时已缓存)
        UserInfoVo cachedInfo = redisCache.getCacheObject("login:" + userId);
        if (cachedInfo != null) {
            // 如果缓存中有，直接返回 (注意：如果用户刚在其他端修改了资料，这里可能有短暂不一致，视业务容忍度而定)
            // 更严谨的做法是每次都查库，或者只缓存 Token，不缓存详细资料。
            // 这里为了演示，我们选择查库以保证数据绝对最新，同时更新缓存。
        }

        // 2. 查库
        User user = this.getById(userId);
        if (user == null) {
            return ResponseResult.errorResult(AppHttpCodeEnum.DATA_NOT_EXIST, "用户不存在");
        }

        // 3. 转换为 VO (排除敏感字段如 passwordHash)
        UserInfoVo userInfoVo = BeanCopyUtils.copyBean(user, UserInfoVo.class);

        // 4. 更新 Redis 缓存 (保证缓存与数据库一致)
        redisCache.setCacheObject("login:" + userId, userInfoVo);

        return ResponseResult.okResult(userInfoVo);
    }

    @Override
    @Transactional
    public ResponseResult updateCurrentUserInfo(Long userId, UserUpdateDTO dto) {
        if (userId == null) {
            return ResponseResult.errorResult(AppHttpCodeEnum.NEED_LOGIN);
        }

        // 1. 查询用户
        User user = this.getById(userId);
        if (user == null) {
            return ResponseResult.errorResult(AppHttpCodeEnum.DATA_NOT_EXIST, "用户不存在");
        }

        // 2. 填充允许修改的字段
        // 注意：不要覆盖 username, role, enterprise_id, password 等关键信息
        if (StringUtils.hasText(dto.getAccount())) {
            user.setAccount(dto.getAccount());
        }
        if (StringUtils.hasText(dto.getEmail())) {
            user.setEmail(dto.getEmail());
        }
        if (StringUtils.hasText(dto.getPhone())) {
            user.setPhone(dto.getPhone());
        }
        if (dto.getAddress() != null) { // 地址允许设为空
            user.setAddress(dto.getAddress());
        }
        if (dto.getAvatar() != null) { // 头像允许更新
            user.setAvatar(dto.getAvatar());
        }

        // 3. 更新数据库 (updated_at 会自动更新如果配置了自动填充，否则手动 set)
        // user.setUpdatedAt(LocalDateTime.now());
        boolean updated = this.updateById(user);

        if (!updated) {
            return ResponseResult.errorResult(AppHttpCodeEnum.SYSTEM_ERROR, "更新失败");
        }

        // 4. 【重要】清除或更新 Redis 缓存
        // 策略 A: 删除缓存，让用户下次请求时重新加载 (推荐，简单安全)
        redisCache.deleteObject("login:" + userId);

        // 策略 B: 更新缓存 (如果需要立即生效且不想查库)
        UserInfoVo newInfoVo = BeanCopyUtils.copyBean(user, UserInfoVo.class);
        redisCache.setCacheObject("login:" + userId, newInfoVo);

        return ResponseResult.okResult(newInfoVo);
    }

    @Override
    @Transactional
    public ResponseResult register(UserRegisterDTO dto){
        // 1. 校验角色合法性
        if (!StringUtils.hasText(dto.getRole()) || !VALID_ROLES.contains(dto.getRole())) {
            return ResponseResult.errorResult(AppHttpCodeEnum.PARAM_ERROR, "非法的角色类型");
        }

        // 2. 特殊角色权限控制 (例如：普通用户不能直接注册为 SUPERVISOR 监管员)
        // 这里可以根据业务需求放开或限制。如果是内部系统，通常限制特定角色只能由管理员创建。
        if ("SUPERVISOR".equals(dto.getRole()) || "ADMIN".equals(dto.getRole())) {
            // 策略 A: 禁止前台直接注册敏感角色
            return ResponseResult.errorResult(AppHttpCodeEnum.PARAM_ERROR, "该角色不支持自助注册，请联系管理员开通");
            // 策略 B: 如果允许，则继续
        }

        // 3. 检查用户名是否存在
        LambdaQueryWrapper<User> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(User::getUsername, dto.getUsername());
        User existUser = userMapper.selectOne(queryWrapper);
        if (existUser != null) {
            return ResponseResult.errorResult(AppHttpCodeEnum.USERNAME_EXIST);
        }

        // 4. 构建用户实体
        User user = new User();
        user.setUsername(dto.getUsername());
        user.setAccount(dto.getAccount());
        user.setPasswordHash(Md5Util.getMD5String(dto.getPassword())); // 建议加盐
        user.setRole(dto.getRole()); // 设置角色
        user.setEnterpriseId(dto.getEnterpriseId());
        user.setIsActive(1); // 默认激活

        // 默认头像等
        if (!StringUtils.hasText(user.getAvatar())) {
            user.setAvatar("https://baitan-bucket.oss-cn-guangzhou.aliyuncs.com/d4e3852a-e825-42d9-abd6-5589601e9fd7.jpg");
        }

        userMapper.insert(user);
        return ResponseResult.okResult();
    }

    @Override
    @Transactional
    public ResponseResult login(UserLoginDTO request) {
        String account = request.getAccount();
        String password = request.getPassword();

        // 查询用户（不分 admin/student，统一查 user 表）
        LambdaQueryWrapper<User> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(User::getAccount, account);
        User user = userMapper.selectOne(queryWrapper);

        if (user == null || !Md5Util.getMD5String(password).equals(user.getPasswordHash())) {
            return ResponseResult.errorResult(AppHttpCodeEnum.LOGIN_ERROR);
        }

        // 生成 token
        String userId = user.getId().toString();
        String jwt = jwtUtil.createToken(userId);

        // 构造返回的用户信息（包含 role！）
        UserInfoVo userInfoVo = BeanCopyUtils.copyBean(user, UserInfoVo.class);
        // 确保 UserInfoVo 有 role 字段
        userInfoVo.setRole(user.getRole());

        // 缓存到 Redis
        redisCache.setCacheObject("login:" + userId, userInfoVo);

        return ResponseResult.okResult(new UserLoginVo(jwt, userInfoVo));
    }
    @Override
    @Transactional
    public ResponseResult changePassword(UserChangePwdDTO request) {
        Long currentUserId = request.getId();

        // 1. 查询用户
        User user = userMapper.selectById(currentUserId);
        if (user == null) {
            return ResponseResult.errorResult(AppHttpCodeEnum.SYSTEM_ERROR, "用户不存在");
        }

        // 2. 验证旧密码
        if (!Md5Util.getMD5String(request.getOldPassword()).equals(user.getPasswordHash())) {
            return ResponseResult.errorResult(AppHttpCodeEnum.OLD_PASSWORD_ERROR);
        }

        // 3. (可选) 基于角色的额外校验
        // 例如：某些超级角色不允许自行修改密码，必须由上级重置？通常不需要，这里仅作示例
        // if ("SUPERVISOR".equals(user.getRole()) && ...)

        // 4. 更新密码
        user.setPasswordHash(Md5Util.getMD5String(request.getNewPassword()));
        userMapper.updateById(user);

        // 5. 清除缓存 (强制重新登录或下次请求刷新缓存)
        redisCache.deleteObject("login:" + currentUserId);

        return ResponseResult.okResult();
    }

    @Override
    public ResponseResult getUserList(UserListDTO userListDTO) {
        Integer currentPage = userListDTO.getPageNum() != null ? userListDTO.getPageNum() : 1;
        Integer pageSize = userListDTO.getPageSize() != null ? userListDTO.getPageSize() : 10;


        UserFilterDTO filter = userListDTO.getFilterForm();
        Page<User> page = new Page<>(currentPage, pageSize);

        // 构建查询条件
        LambdaQueryWrapper<User> queryWrapper = new LambdaQueryWrapper<>();

        if (filter.getUsername() != null && !filter.getUsername().trim().isEmpty()) {
            queryWrapper.like(User::getUsername, filter.getUsername().trim());
        }
        if (filter.getEmail() != null && !filter.getEmail().trim().isEmpty()) {
            queryWrapper.like(User::getEmail, filter.getEmail().trim());
        }
        if (filter.getAddress() != null && !filter.getAddress().trim().isEmpty()) {
            queryWrapper.like(User::getAddress, filter.getAddress().trim());
        }

        queryWrapper.orderByAsc(User::getId);

        // 执行分页查询
        page(page, queryWrapper);

        // 获取数据
        List<User> userList = page.getRecords();

        // 封装VO
        List<UserVo> userVoList = BeanCopyUtils.copyBeanList(userList, UserVo.class);

        // 返回结果
        PageVo pageVo = new PageVo(userVoList, page.getTotal());
        return ResponseResult.okResult(pageVo);
    }

}
