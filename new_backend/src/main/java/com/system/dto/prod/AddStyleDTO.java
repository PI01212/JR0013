package com.system.dto.prod;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class AddStyleDTO {
    @NotBlank(message = "款式名称不能为空")
    private String styleName;

    @NotBlank(message = "款式编码不能为空")
    private String styleCode;

    private String description;

    @NotNull(message = "基准报价不能为空")
    private BigDecimal basePrice;
}
