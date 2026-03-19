package com.system.controller;

import com.system.annotation.RequireAuth;
import com.system.dto.Customer.*;
import com.system.entity.ProductAndStock.ShoeStyle;
import com.system.entity.ResponseResult;
import com.system.entity.User.Customer;
import com.system.service.CustomerService;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/customer")
public class CustomerController {

    @Autowired
    private CustomerService customerService;
    @GetMapping("/list-simple")
    public ResponseResult getSimpleStudentList() {
        List<Customer> lists = customerService.list();
        return ResponseResult.okResult(lists);
    }
    /**
     * 新增客户
     */
    @PostMapping("/add")
    @RequireAuth
    public ResponseResult add(@RequestBody @Valid AddCustomerDTO dto) {
        try {
            return customerService.addCustomer(dto);
        } catch (Exception e) {
            log.error("新增客户失败", e);
            return ResponseResult.errorResult(com.system.enums.AppHttpCodeEnum.SYSTEM_ERROR);
        }
    }

    /**
     * 删除客户
     */
    @DeleteMapping("/delete/{id}")
    @RequireAuth
    public ResponseResult delete(@PathVariable Long id) {
        try {
            return customerService.deleteCustomer(id);
        } catch (Exception e) {
            log.error("删除客户失败", e);
            return ResponseResult.errorResult(com.system.enums.AppHttpCodeEnum.SYSTEM_ERROR);
        }
    }

    /**
     * 修改客户信息
     */
    @PutMapping("/update")
    @RequireAuth
    public ResponseResult update(@RequestBody @Valid UpdateCustomerDTO dto) {
        try {
            return customerService.updateCustomer(dto);
        } catch (Exception e) {
            log.error("修改客户失败", e);
            return ResponseResult.errorResult(com.system.enums.AppHttpCodeEnum.SYSTEM_ERROR);
        }
    }

    /**
     * 获取客户详情
     */
    @GetMapping("/detail/{id}")
    @RequireAuth
    public ResponseResult getDetail(@PathVariable Long id) {
        try {
            return customerService.getCustomerDetail(id);
        } catch (Exception e) {
            log.error("获取客户详情失败", e);
            return ResponseResult.errorResult(com.system.enums.AppHttpCodeEnum.SYSTEM_ERROR);
        }
    }

    /**
     * 获取客户列表 (分页 + 筛选)
     */
    @PostMapping("/list")
    @RequireAuth
    public ResponseResult getList(@RequestBody CustomerListDTO dto) {
        try {
            return customerService.getCustomerList(dto);
        } catch (Exception e) {
            log.error("获取客户列表失败", e);
            return ResponseResult.errorResult(com.system.enums.AppHttpCodeEnum.SYSTEM_ERROR);
        }
    }
}