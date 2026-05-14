package com.example.optical.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;

@Data
@TableName("purchase_order_detail")
public class PurchaseOrderDetail {

    @TableId(value = "detail_id", type = IdType.AUTO)
    private Long detailId;

    private Long purchaseId;
    private Long productId;
    private Integer quantity;
    private BigDecimal purchasePrice;
    private BigDecimal subtotal;
}
