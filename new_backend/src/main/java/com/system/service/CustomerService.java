package com.system.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.system.dto.Customer.*;

import com.system.entity.ResponseResult;
import com.system.entity.User.Customer;

public interface CustomerService extends IService<Customer> {

    ResponseResult addCustomer(AddCustomerDTO dto);

    ResponseResult deleteCustomer(Long id);

    ResponseResult updateCustomer(UpdateCustomerDTO dto);

    ResponseResult getCustomerDetail(Long id);

    ResponseResult getCustomerList(CustomerListDTO dto);
}