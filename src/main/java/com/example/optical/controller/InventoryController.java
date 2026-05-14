package com.example.optical.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.optical.entity.Inventory;
import com.example.optical.entity.Product;
import com.example.optical.service.InventoryService;
import com.example.optical.service.ProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Controller
@RequiredArgsConstructor
public class InventoryController {

    private final InventoryService inventoryService;
    private final ProductService productService;

    @GetMapping("/inventory")
    public String list(@RequestParam(value = "keyword", required = false) String keyword, Model model) {
        List<Product> products = productService.list(new LambdaQueryWrapper<Product>().orderByDesc(Product::getProductId));
        Map<Long, Product> productMap = products.stream().collect(Collectors.toMap(Product::getProductId, Function.identity()));
        List<Inventory> inventories = inventoryService.list(new LambdaQueryWrapper<Inventory>().orderByDesc(Inventory::getInventoryId));
        if (StringUtils.hasText(keyword)) {
            inventories = inventories.stream()
                    .filter(inv -> {
                        Product product = productMap.get(inv.getProductId());
                        return product != null && (product.getProductName().contains(keyword) || product.getProductCode().contains(keyword));
                    })
                    .toList();
        }
        model.addAttribute("inventories", inventories);
        model.addAttribute("products", products);
        model.addAttribute("productMap", productMap);
        model.addAttribute("keyword", keyword);
        model.addAttribute("lowStockList", inventoryService.lowStockWarnings());
        model.addAttribute("nearExpiryList", inventoryService.nearExpiryWarnings());
        return "inventory/list";
    }

    @PostMapping("/inventory/in")
    public String stockIn(@RequestParam("productId") Long productId,
                          @RequestParam(value = "batchNo", required = false) String batchNo,
                          @RequestParam("quantity") Integer quantity,
                          @RequestParam(value = "expiryDate", required = false) LocalDate expiryDate,
                          @RequestParam(value = "location", required = false) String location,
                          RedirectAttributes redirectAttributes) {
        try {
            inventoryService.stockIn(productId, batchNo, quantity, expiryDate, location);
            redirectAttributes.addFlashAttribute("success", "入库成功");
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/inventory";
    }

    @PostMapping("/inventory/out")
    public String stockOut(@RequestParam("inventoryId") Long inventoryId,
                           @RequestParam("quantity") Integer quantity,
                           RedirectAttributes redirectAttributes) {
        try {
            inventoryService.stockOut(inventoryId, quantity);
            redirectAttributes.addFlashAttribute("success", "出库成功");
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/inventory";
    }

    @PostMapping("/inventory/check")
    public String check(@RequestParam("inventoryId") Long inventoryId,
                        @RequestParam("quantity") Integer quantity,
                        @RequestParam("status") String status,
                        RedirectAttributes redirectAttributes) {
        inventoryService.inventoryCheck(inventoryId, quantity, status);
        redirectAttributes.addFlashAttribute("success", "库存盘点已保存");
        return "redirect:/inventory";
    }
}
