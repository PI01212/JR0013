package com.system.dto.prod;

import lombok.Data;

@Data
public class StyleListDTO {
    private Integer pageNum = 1;
    private Integer pageSize = 10;
    private String styleName; // 模糊搜索
    private String styleCode; // 精确或模糊
}