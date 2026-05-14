package com.example.optical.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("inventory")
public class Inventory {

    @TableId(value = "inventory_id", type = IdType.AUTO)
    private Long inventoryId;

    private Long productId;
    private String batchNo;
    private Integer quantity;
    private LocalDate expiryDate;
    private LocalDate inDate;
    private String location;
    private String status;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
