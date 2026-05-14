package com.example.optical.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.optical.entity.Customer;
import com.example.optical.entity.SaleOrder;
import com.example.optical.service.CustomerService;
import com.example.optical.service.SaleOrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Controller
@RequiredArgsConstructor
public class AfterSaleController {

    private final com.example.optical.service.AfterSaleService afterSaleService;
    private final CustomerService customerService;
    private final SaleOrderService saleOrderService;

    @GetMapping("/services")
    public String list(Model model) {
        Map<Long, Customer> customerMap = customerService.list().stream()
                .collect(Collectors.toMap(Customer::getCustomerId, Function.identity()));
        model.addAttribute("services", afterSaleService.list(new LambdaQueryWrapper<com.example.optical.entity.AfterSaleService>()
                .orderByDesc(com.example.optical.entity.AfterSaleService::getServiceId)));
        model.addAttribute("customers", customerMap.values());
        model.addAttribute("sales", saleOrderService.list(new LambdaQueryWrapper<SaleOrder>().orderByDesc(SaleOrder::getSaleId)));
        model.addAttribute("customerMap", customerMap);
        return "service/list";
    }

    @PostMapping("/services/save")
    public String save(@ModelAttribute com.example.optical.entity.AfterSaleService service,
                       RedirectAttributes redirectAttributes) {
        if (service.getServiceDate() == null) {
            service.setServiceDate(LocalDate.now());
        }
        service.setStatus(service.getStatus() == null ? "PROCESSING" : service.getStatus());
        service.setCreateTime(LocalDateTime.now());
        service.setUpdateTime(LocalDateTime.now());
        afterSaleService.save(service);
        redirectAttributes.addFlashAttribute("success", "售后记录新增成功");
        return "redirect:/services";
    }

    @PostMapping("/services/update")
    public String update(@ModelAttribute com.example.optical.entity.AfterSaleService service,
                         RedirectAttributes redirectAttributes) {
        service.setUpdateTime(LocalDateTime.now());
        afterSaleService.updateById(service);
        redirectAttributes.addFlashAttribute("success", "售后处理结果已更新");
        return "redirect:/services";
    }
}
