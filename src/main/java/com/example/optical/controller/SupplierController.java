package com.example.optical.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.optical.entity.Supplier;
import com.example.optical.service.SupplierService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDateTime;

@Controller
@RequiredArgsConstructor
public class SupplierController {

    private final SupplierService supplierService;

    @GetMapping("/suppliers")
    public String list(@RequestParam(value = "keyword", required = false) String keyword, Model model) {
        LambdaQueryWrapper<Supplier> wrapper = new LambdaQueryWrapper<Supplier>().orderByDesc(Supplier::getSupplierId);
        if (StringUtils.hasText(keyword)) {
            wrapper.and(w -> w.like(Supplier::getSupplierName, keyword).or().like(Supplier::getContactName, keyword));
        }
        model.addAttribute("suppliers", supplierService.list(wrapper));
        model.addAttribute("keyword", keyword);
        return "purchase/suppliers";
    }

    @PostMapping("/suppliers/save")
    public String save(@ModelAttribute Supplier supplier, RedirectAttributes redirectAttributes) {
        supplier.setStatus(StringUtils.hasText(supplier.getStatus()) ? supplier.getStatus() : "ACTIVE");
        supplier.setCreateTime(LocalDateTime.now());
        supplier.setUpdateTime(LocalDateTime.now());
        supplierService.save(supplier);
        redirectAttributes.addFlashAttribute("success", "供应商新增成功");
        return "redirect:/suppliers";
    }

    @PostMapping("/suppliers/update")
    public String update(@ModelAttribute Supplier supplier, RedirectAttributes redirectAttributes) {
        supplier.setUpdateTime(LocalDateTime.now());
        supplierService.updateById(supplier);
        redirectAttributes.addFlashAttribute("success", "供应商修改成功");
        return "redirect:/suppliers";
    }
}
