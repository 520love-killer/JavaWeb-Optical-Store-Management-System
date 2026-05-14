package com.example.optical.service;

import com.example.optical.vo.DashboardVO;
import com.example.optical.vo.StatisticsVO;

public interface StatisticsService {

    DashboardVO dashboard();

    StatisticsVO statistics();

    void clearStatisticsCache();
}
