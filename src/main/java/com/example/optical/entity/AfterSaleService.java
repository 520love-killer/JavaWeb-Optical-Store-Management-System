package com.example.optical.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("after_sale_service")
public class AfterSaleService {

    @TableId(value = "service_id", type = IdType.AUTO)
    private Long serviceId;

    private Long saleId;
    private Long customerId;
    private String serviceType;
    private String repairContent;
    private String processResult;
    private LocalDate serviceDate;
    private String status;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
