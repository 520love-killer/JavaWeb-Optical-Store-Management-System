package com.example.optical.service.impl;

import com.example.optical.mapper.SaleOrderDetailMapper;
import com.example.optical.mapper.SaleOrderMapper;
import com.example.optical.service.InventoryService;
import com.example.optical.service.StatisticsService;
import com.example.optical.utils.DateUtil;
import com.example.optical.utils.RedisUtil;
import com.example.optical.vo.DashboardVO;
import com.example.optical.vo.StatisticsVO;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
public class StatisticsServiceImpl implements StatisticsService {

    private final SaleOrderMapper saleOrderMapper;
    private final SaleOrderDetailMapper saleOrderDetailMapper;
    private final InventoryService inventoryService;
    private final RedisUtil redisUtil;

    @Value("${optical.redis.cache-expire-seconds:300}")
    private long cacheExpireSeconds;

    @Override
    public DashboardVO dashboard() {
        String key = "stats:dashboard";
        DashboardVO cached = redisUtil.get(key, DashboardVO.class);
        if (cached != null) {
            return cached;
        }
        DashboardVO dashboard = new DashboardVO();
        dashboard.setTodaySales(defaultMoney(saleOrderMapper.sumPaidAmount(DateUtil.startOfToday(), DateUtil.endOfToday())));
        dashboard.setMonthSales(defaultMoney(saleOrderMapper.sumPaidAmount(DateUtil.startOfMonth(), DateUtil.endOfToday())));
        dashboard.setTotalOrders(saleOrderMapper.countValidOrders());
        dashboard.setInventoryTotal(inventoryService.totalQuantity());
        dashboard.setLowStockCount((long) inventoryService.lowStockWarnings().size());
        dashboard.setNearExpiryCount((long) inventoryService.nearExpiryWarnings().size());
        redisUtil.set(key, dashboard, cacheExpireSeconds);
        return dashboard;
    }

    @Override
    public StatisticsVO statistics() {
        String key = "stats:charts";
        StatisticsVO cached = redisUtil.get(key, StatisticsVO.class);
        if (cached != null) {
            return cached;
        }
        StatisticsVO vo = new StatisticsVO();
        vo.setHotProducts(saleOrderDetailMapper.selectHotProducts());
        vo.setCategorySales(saleOrderDetailMapper.selectCategorySales());
        vo.setPaymentSales(saleOrderMapper.selectPaymentSales());
        redisUtil.set(key, vo, cacheExpireSeconds);
        return vo;
    }

    @Override
    public void clearStatisticsCache() {
        redisUtil.delete("stats:dashboard");
        redisUtil.delete("stats:charts");
    }

    private BigDecimal defaultMoney(BigDecimal value) {
        return value == null ? BigDecimal.ZERO : value;
    }
}
