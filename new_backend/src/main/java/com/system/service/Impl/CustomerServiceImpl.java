package com.system.service.Impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.system.dto.Customer.*;

import com.system.entity.ResponseResult;
import com.system.entity.User.Customer;
import com.system.entity.User.User;
import com.system.enums.AppHttpCodeEnum;
import com.system.mapper.CustomerMapper;
import com.system.service.CustomerService;
import com.system.service.UserService;
import com.system.utils.BeanCopyUtils;
import com.system.vo.PageVo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;

@Service
public class CustomerServiceImpl extends ServiceImpl<CustomerMapper, Customer> implements CustomerService {

    @Autowired
    private CustomerMapper customerMapper;

    @Autowired
    private UserService userService;

    @Override
    @Transactional
    public ResponseResult addCustomer(AddCustomerDTO dto) {
        // 1. 校验跟单员是否存在且角色正确 (可选，视业务严格程度而定)
        User follower = userService.getById(dto.getFollowerUserId());
        if (follower == null) {
            return ResponseResult.errorResult(AppHttpCodeEnum.SYSTEM_ERROR, "指定的跟单员不存在");
        }
        // 如果系统严格限制只有 FOLLOW_UP 角色才能跟单，可解开以下注释
        /*
        if (!"FOLLOW_UP".equals(follower.getRole())) {
            return ResponseResult.errorResult(AppHttpCodeEnum.SYSTEM_ERROR, "指定用户不是跟单员角色");
        }
        */

        // 2. 转换 DTO 到 Entity
        Customer customer = BeanCopyUtils.copyBean(dto, Customer.class);

        // 3. 设置默认值
        if (!StringUtils.hasText(customer.getLevel())) {
            customer.setLevel("NORMAL");
        }

        // 4. 插入数据库
        boolean saveSuccess = save(customer);
        if (saveSuccess) {
            return ResponseResult.okResult(customer.getCustomerId());
        } else {
            return ResponseResult.errorResult(AppHttpCodeEnum.SYSTEM_ERROR, "新增失败");
        }
    }

    @Override
    @Transactional
    public ResponseResult deleteCustomer(Long id) {
        // 检查是否存在
        Customer customer = getById(id);
        if (customer == null) {
            return ResponseResult.errorResult(AppHttpCodeEnum.SYSTEM_ERROR, "客户不存在");
        }

        // 【重要】：实际生产中，如果该客户有关联的销售订单，禁止删除！
        // 这里仅做简单演示，建议改为逻辑删除 (如增加 is_deleted 字段)
        boolean removeSuccess = removeById(id);
        if (removeSuccess) {
            return ResponseResult.okResult();
        } else {
            return ResponseResult.errorResult(AppHttpCodeEnum.SYSTEM_ERROR, "删除失败");
        }
    }

    @Override
    @Transactional
    public ResponseResult updateCustomer(UpdateCustomerDTO dto) {
        // 1. 检查客户是否存在
        Customer oldCustomer = getById(dto.getCustomerId());
        if (oldCustomer == null) {
            return ResponseResult.errorResult(AppHttpCodeEnum.SYSTEM_ERROR, "客户不存在");
        }

        // 2. 如果更换了跟单员，校验新跟单员
        if (dto.getFollowerUserId() != null && !dto.getFollowerUserId().equals(oldCustomer.getFollowerUserId())) {
            User newFollower = userService.getById(dto.getFollowerUserId());
            if (newFollower == null) {
                return ResponseResult.errorResult(AppHttpCodeEnum.SYSTEM_ERROR, "新的跟单员不存在");
            }
        }

        // 3. 拷贝属性
        Customer updateEntity = BeanCopyUtils.copyBean(dto, Customer.class);

        // 4. 执行更新
        boolean updateSuccess = updateById(updateEntity);
        if (updateSuccess) {
            return ResponseResult.okResult();
        } else {
            return ResponseResult.errorResult(AppHttpCodeEnum.SYSTEM_ERROR, "更新失败");
        }
    }

    @Override
    public ResponseResult getCustomerDetail(Long id) {
        Customer customer = getById(id);
        if (customer == null) {
            return ResponseResult.errorResult(AppHttpCodeEnum.SYSTEM_ERROR, "客户不存在");
        }

        // 可选：组装 VO，将 followerUserId 转换为用户名返回
        return ResponseResult.okResult(customer);
    }

    @Override
    public ResponseResult getCustomerList(CustomerListDTO dto) {
        Integer currentPage = dto.getPageNum() != null ? dto.getPageNum() : 1;
        Integer pageSize = dto.getPageSize() != null ? dto.getPageSize() : 10;

        Page<Customer> page = new Page<>(currentPage, pageSize);
        LambdaQueryWrapper<Customer> queryWrapper = new LambdaQueryWrapper<>();

        // 动态构建查询条件
        if (StringUtils.hasText(dto.getCustomerName())) {
            queryWrapper.like(Customer::getCustomerName, dto.getCustomerName());
        }
        if (StringUtils.hasText(dto.getLevel())) {
            queryWrapper.eq(Customer::getLevel, dto.getLevel());
        }
        if (dto.getFollowerUserId() != null) {
            queryWrapper.eq(Customer::getFollowerUserId, dto.getFollowerUserId());
        }
        if (StringUtils.hasText(dto.getContactInfo())) {
            queryWrapper.like(Customer::getContactInfo, dto.getContactInfo());
        }

        // 默认按创建时间倒序
        queryWrapper.orderByDesc(Customer::getCreatedAt);

        // 执行分页查询
        Page<Customer> resultPage = page(page, queryWrapper);

        // 封装返回结果
        List<Customer> records = resultPage.getRecords();
        PageVo pageVo = new PageVo(records, resultPage.getTotal());

        return ResponseResult.okResult(pageVo);
    }
}