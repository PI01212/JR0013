package com.system.dto.Enterprise;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 企业查询/列表 DTO (包含分页和筛选条件)
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class EnterpriseListDTO {
    private Integer pageNum = 1;
    private Integer pageSize = 10;

    // 筛选条件
    private String enterpriseName; // 模糊搜索
    private String enterpriseType; // 精确匹配
    private Integer status;        // 精确匹配
    private String contactPhone;
}