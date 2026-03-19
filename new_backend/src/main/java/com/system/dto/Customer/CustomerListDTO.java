package com.system.dto.Customer;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 客户列表查询 DTO
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class CustomerListDTO {
    private Integer pageNum = 1;
    private Integer pageSize = 10;

    // 筛选条件
    private String customerName; // 模糊搜索
    private String level;        // 精确匹配 (PREMIUM/NORMAL)
    private Long followerUserId; // 按跟单员筛选
    private String contactInfo;  // 模糊搜索联系方式
}