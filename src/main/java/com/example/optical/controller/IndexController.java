package com.example.optical.controller;

import com.example.optical.service.InventoryService;
import com.example.optical.service.StatisticsService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
@RequiredArgsConstructor
public class IndexController {

    private final StatisticsService statisticsService;
    private final InventoryService inventoryService;

    @GetMapping({"/", "/index"})
    public String index(Model model, HttpServletRequest request) {
        model.addAttribute("currentUser", request.getAttribute("currentUser"));
        model.addAttribute("dashboard", statisticsService.dashboard());
        model.addAttribute("lowStockList", inventoryService.lowStockWarnings());
        model.addAttribute("nearExpiryList", inventoryService.nearExpiryWarnings());
        return "index";
    }
}
