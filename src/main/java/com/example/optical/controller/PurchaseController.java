package com.example.optical.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.optical.dto.PurchaseCreateDTO;
import com.example.optical.entity.Employee;
import com.example.optical.entity.Product;
import com.example.optical.entity.PurchaseOrder;
import com.example.optical.entity.Supplier;
import com.example.optical.service.ProductService;
import com.example.optical.service.PurchaseOrderDetailService;
import com.example.optical.service.PurchaseService;
import com.example.optical.service.SupplierService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Controller
@RequiredArgsConstructor
public class PurchaseController {

    private final PurchaseService purchaseService;
    private final PurchaseOrderDetailService purchaseOrderDetailService;
    private final SupplierService supplierService;
    private final ProductService productService;

    @GetMapping("/purchases")
    public String list(Model model) {
        Map<Long, Supplier> supplierMap = supplierService.list().stream()
                .collect(Collectors.toMap(Supplier::getSupplierId, Function.identity()));
        model.addAttribute("purchases", purchaseService.list(new LambdaQueryWrapper<PurchaseOrder>().orderByDesc(PurchaseOrder::getPurchaseId)));
        model.addAttribute("supplierMap", supplierMap);
        return "purchase/list";
    }

    @GetMapping("/purchases/create")
    public String createPage(Model model) {
        model.addAttribute("suppliers", supplierService.list(new LambdaQueryWrapper<Supplier>().eq(Supplier::getStatus, "ACTIVE")));
        model.addAttribute("products", productService.list(new LambdaQueryWrapper<Product>().eq(Product::getStatus, "ACTIVE")));
        return "purchase/create";
    }

    @PostMapping("/purchases/create")
    public String create(@ModelAttribute PurchaseCreateDTO dto,
                         HttpServletRequest request,
                         RedirectAttributes redirectAttributes) {
        try {
            Employee employee = (Employee) request.getAttribute("currentUser");
            Long purchaseId = purchaseService.createPurchase(dto, employee);
            redirectAttributes.addFlashAttribute("success", "采购入库成功，采购单号：" + purchaseId);
            return "redirect:/purchases";
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
            return "redirect:/purchases/create";
        }
    }

    @GetMapping("/purchases/detail/{id}")
    public String detail(@PathVariable("id") Long id, Model model) {
        model.addAttribute("purchase", purchaseService.getById(id));
        model.addAttribute("details", purchaseOrderDetailService.list(new LambdaQueryWrapper<com.example.optical.entity.PurchaseOrderDetail>()
                .eq(com.example.optical.entity.PurchaseOrderDetail::getPurchaseId, id)));
        model.addAttribute("productMap", productService.list().stream()
                .collect(Collectors.toMap(Product::getProductId, Function.identity())));
        return "purchase/detail";
    }
}
