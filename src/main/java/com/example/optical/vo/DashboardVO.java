package com.example.optical.vo;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class DashboardVO {

    private BigDecimal todaySales = BigDecimal.ZERO;
    private BigDecimal monthSales = BigDecimal.ZERO;
    private Long totalOrders = 0L;
    private Long inventoryTotal = 0L;
    private Long lowStockCount = 0L;
    private Long nearExpiryCount = 0L;
}
