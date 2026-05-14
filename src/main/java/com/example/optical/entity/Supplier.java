package com.example.optical.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("supplier")
public class Supplier {

    @TableId(value = "supplier_id", type = IdType.AUTO)
    private Long supplierId;

    private String supplierName;
    private String contactName;
    private String phone;
    private String address;
    private String license;
    private String status;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
