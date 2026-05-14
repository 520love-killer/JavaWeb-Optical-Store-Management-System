package com.example.optical.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Data
public class SaleOrderCreateDTO {

    @NotNull(message = "客户不能为空")
    private Long customerId;

    private BigDecimal discount = BigDecimal.ZERO;

    @NotBlank(message = "支付方式不能为空")
    private String paymentMethod;

    @NotBlank(message = "防重复提交 token 不能为空")
    private String submitToken;

    @Valid
    @NotEmpty(message = "至少选择一个商品")
    private List<SaleOrderItemDTO> items = new ArrayList<>();
}
