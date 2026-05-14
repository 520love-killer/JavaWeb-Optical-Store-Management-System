package com.example.optical.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
public class PurchaseCreateDTO {

    @NotNull(message = "供应商不能为空")
    private Long supplierId;

    @Valid
    @NotEmpty(message = "至少选择一个采购商品")
    private List<PurchaseItemDTO> items = new ArrayList<>();
}
