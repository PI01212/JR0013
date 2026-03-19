package com.system.dto.order;

import jakarta.validation.constraints.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 创建/更新销售订单 DTO
 */
@Data
public class SalesOrderDTO {
    private Long salesOrderId; // 更新时必填

    @NotNull(message = "客户ID不能为空", groups = CreateGroup.class)
    private Long customerId;

    @NotNull(message = "跟单员ID不能为空")
    private Long followerUserId;

    @NotNull(message = "款式ID不能为空")
    private Long styleId;

    @NotBlank(message = "尺码不能为空")
    private String sizeSpec;

    @NotBlank(message = "颜色不能为空")
    private String colorSpec;

    @NotNull(message = "数量不能为空")
    @Min(value = 1, message = "数量至少为1")
    private Integer quantity;

    @NotNull(message = "单价不能为空")
    @DecimalMin(value = "0.00", message = "单价不能为负数")
    private BigDecimal unitPrice;

    private String deliveryRequirement;

    @Future(message = "期望交付日期必须是未来时间")
    private LocalDate expectedDeliveryDate;

    private Long producerUserId; // 指派生产对接人

    // 分组校验接口
    public interface CreateGroup {}
    public interface UpdateGroup {}
}
