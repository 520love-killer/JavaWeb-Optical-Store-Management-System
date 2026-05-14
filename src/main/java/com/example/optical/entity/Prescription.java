package com.example.optical.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("prescription")
public class Prescription {

    @TableId(value = "prescription_id", type = IdType.AUTO)
    private Long prescriptionId;

    private Long customerId;
    private Long optometristId;
    private LocalDate prescriptionDate;
    private BigDecimal rightDegree;
    private BigDecimal leftDegree;
    private BigDecimal rightAstigmatism;
    private BigDecimal leftAstigmatism;
    private Integer rightAxis;
    private Integer leftAxis;
    private BigDecimal pd;
    private String result;
    private String remark;
    private LocalDateTime createTime;
}
