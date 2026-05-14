package com.example.optical.controller;

import com.example.optical.service.InventoryService;
import com.example.optical.service.StatisticsService;
import com.example.optical.utils.Result;
import com.example.optical.vo.StatisticsVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ResponseBody;

@Controller
@RequiredArgsConstructor
public class StatisticsController {

    private final StatisticsService statisticsService;
    private final InventoryService inventoryService;

    @GetMapping("/statistics")
    public String index(Model model) {
        model.addAttribute("dashboard", statisticsService.dashboard());
        model.addAttribute("lowStockList", inventoryService.lowStockWarnings());
        return "statistics/index";
    }

    @GetMapping("/statistics/chart-data")
    @ResponseBody
    public Result<StatisticsVO> chartData() {
        return Result.success(statisticsService.statistics());
    }
}
