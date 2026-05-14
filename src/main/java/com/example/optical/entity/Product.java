package com.example.optical.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("product")
public class Product {

    @TableId(value = "product_id", type = IdType.AUTO)
    private Long productId;

    private String productCode;
    private String productName;
    private String category;
    private String brand;
    private String model;
    private String refractiveIndex;
    private BigDecimal costPrice;
    private BigDecimal salePrice;
    private BigDecimal memberPrice;
    private String barcode;
    private LocalDate expiryDate;
    private String batchNo;
    private String status;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
