package com.system.dto.order;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 发货录入 DTO
 */
@Data
public class ProdDeliveryDTO {
    @NotNull(message = "生产订单ID不能为空")
    private Long prodOrderId;

    @NotBlank(message = "物流单号不能为空")
    private String logisticsNo;

    @NotBlank(message = "物流方式不能为空")
    private String deliveryMethod;
}
