package com.example.optical.vo;

import lombok.Data;

import java.time.LocalDate;

@Data
public class InventoryWarningVO {

    private Long inventoryId;
    private Long productId;
    private String productName;
    private String productCode;
    private String brand;
    private String category;
    private String batchNo;
    private Integer quantity;
    private LocalDate expiryDate;
    private String location;
}
