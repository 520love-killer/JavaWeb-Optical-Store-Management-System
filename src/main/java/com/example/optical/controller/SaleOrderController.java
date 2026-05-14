package com.example.optical.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.optical.dto.SaleOrderCreateDTO;
import com.example.optical.entity.Customer;
import com.example.optical.entity.Employee;
import com.example.optical.entity.Product;
import com.example.optical.entity.SaleOrder;
import com.example.optical.service.CustomerService;
import com.example.optical.service.EmployeeService;
import com.example.optical.service.ProductService;
import com.example.optical.service.SaleOrderService;
import com.example.optical.utils.IdUtil;
import com.example.optical.utils.RedisUtil;
import com.example.optical.utils.Result;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Controller
@RequiredArgsConstructor
public class SaleOrderController {

    private final SaleOrderService saleOrderService;
    private final CustomerService customerService;
    private final ProductService productService;
    private final EmployeeService employeeService;
    private final RedisUtil redisUtil;

    @GetMapping("/sales")
    public String list(Model model) {
        Map<Long, Customer> customerMap = customerService.list().stream()
                .collect(Collectors.toMap(Customer::getCustomerId, Function.identity()));
        Map<Long, Employee> employeeMap = employeeService.list().stream()
                .collect(Collectors.toMap(Employee::getEmployeeId, Function.identity()));
        model.addAttribute("sales", saleOrderService.list(new LambdaQueryWrapper<SaleOrder>().orderByDesc(SaleOrder::getSaleId)));
        model.addAttribute("customerMap", customerMap);
        model.addAttribute("employeeMap", employeeMap);
        return "sale/list";
    }

    @GetMapping("/sales/create")
    public String createPage(Model model) {
        String submitToken = IdUtil.simpleUuid();
        redisUtil.set("submit:sale:" + submitToken, "1", 600);
        model.addAttribute("submitToken", submitToken);
        model.addAttribute("customers", customerService.list(new LambdaQueryWrapper<Customer>().orderByDesc(Customer::getCustomerId)));
        model.addAttribute("products", productService.list(new LambdaQueryWrapper<Product>()
                .eq(Product::getStatus, "ACTIVE")
                .orderByDesc(Product::getProductId)));
        return "sale/create";
    }

    @PostMapping("/sales/create")
    public String create(@ModelAttribute SaleOrderCreateDTO dto,
                         HttpServletRequest request,
                         RedirectAttributes redirectAttributes) {
        try {
            Employee employee = (Employee) request.getAttribute("currentUser");
            Long saleId = saleOrderService.createSaleOrder(dto, employee);
            redirectAttributes.addFlashAttribute("success", "销售订单创建成功，订单号：" + saleId);
            return "redirect:/sales";
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
            return "redirect:/sales/create";
        }
    }

    @GetMapping("/sales/detail/{id}")
    public String detail(@PathVariable("id") Long id, Model model) {
        model.addAttribute("detail", saleOrderService.detail(id));
        return "sale/detail";
    }

    @PostMapping("/sales/cancel/{id}")
    public String cancel(@PathVariable("id") Long id, RedirectAttributes redirectAttributes) {
        saleOrderService.cancel(id);
        redirectAttributes.addFlashAttribute("success", "订单已取消");
        return "redirect:/sales";
    }

    @GetMapping("/sales/submit-token")
    @ResponseBody
    public Result<String> submitToken() {
        String token = IdUtil.simpleUuid();
        redisUtil.set("submit:sale:" + token, LocalDateTime.now().toString(), 600);
        return Result.success(token);
    }
}
