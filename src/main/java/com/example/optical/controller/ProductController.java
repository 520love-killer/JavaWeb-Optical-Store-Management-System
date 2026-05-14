package com.example.optical.controller;

import com.example.optical.entity.Product;
import com.example.optical.service.ProductService;
import com.example.optical.utils.Result;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;

    @GetMapping("/products")
    public String list(@RequestParam(value = "keyword", required = false) String keyword,
                       @RequestParam(value = "category", required = false) String category,
                       @RequestParam(value = "brand", required = false) String brand,
                       Model model) {
        model.addAttribute("products", productService.search(keyword, category, brand));
        model.addAttribute("keyword", keyword);
        model.addAttribute("category", category);
        model.addAttribute("brand", brand);
        return "product/list";
    }

    @GetMapping("/products/detail/{id}")
    @ResponseBody
    public Result<Product> detail(@PathVariable("id") Long id) {
        Product product = productService.getProductWithCache(id);
        return product == null ? Result.error("商品不存在") : Result.success(product);
    }

    @PostMapping("/products/save")
    public String save(@ModelAttribute Product product, RedirectAttributes redirectAttributes) {
        try {
            productService.saveProduct(product);
            redirectAttributes.addFlashAttribute("success", "商品新增成功");
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/products";
    }

    @PostMapping("/products/update")
    public String update(@ModelAttribute Product product, RedirectAttributes redirectAttributes) {
        try {
            productService.updateProduct(product);
            redirectAttributes.addFlashAttribute("success", "商品修改成功");
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/products";
    }

    @PostMapping("/products/delete/{id}")
    public String delete(@PathVariable("id") Long id, RedirectAttributes redirectAttributes) {
        productService.disableProduct(id);
        redirectAttributes.addFlashAttribute("success", "商品已禁用");
        return "redirect:/products";
    }
}
