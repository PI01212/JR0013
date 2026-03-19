package com.system.dto.prod;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class UpdateStyleDTO {
    @NotNull(message = "款式ID不能为空")
    private Long styleId;

    private String styleName;
    private String styleCode;
    private String description;
    private BigDecimal basePrice;
}
