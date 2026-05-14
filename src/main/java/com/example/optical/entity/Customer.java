package com.example.optical.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("customer")
public class Customer {

    @TableId(value = "customer_id", type = IdType.AUTO)
    private Long customerId;

    private String customerName;
    private String phone;
    private String gender;
    private Integer age;
    private String memberLevel;
    private Integer points;
    private BigDecimal rightDegree;
    private BigDecimal leftDegree;
    private BigDecimal pd;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
