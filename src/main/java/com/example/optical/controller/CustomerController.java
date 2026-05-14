package com.example.optical.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.optical.entity.Customer;
import com.example.optical.entity.Prescription;
import com.example.optical.entity.SaleOrder;
import com.example.optical.service.CustomerService;
import com.example.optical.service.PrescriptionService;
import com.example.optical.service.SaleOrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDateTime;

@Controller
@RequiredArgsConstructor
public class CustomerController {

    private final CustomerService customerService;
    private final PrescriptionService prescriptionService;
    private final SaleOrderService saleOrderService;

    @GetMapping("/customers")
    public String list(@RequestParam(value = "keyword", required = false) String keyword, Model model) {
        LambdaQueryWrapper<Customer> wrapper = new LambdaQueryWrapper<Customer>().orderByDesc(Customer::getCustomerId);
        if (StringUtils.hasText(keyword)) {
            wrapper.and(w -> w.like(Customer::getCustomerName, keyword).or().like(Customer::getPhone, keyword));
        }
        model.addAttribute("customers", customerService.list(wrapper));
        model.addAttribute("keyword", keyword);
        return "customer/list";
    }

    @GetMapping("/customers/detail/{id}")
    public String detail(@PathVariable("id") Long id, Model model) {
        model.addAttribute("customer", customerService.getById(id));
        model.addAttribute("prescriptions", prescriptionService.list(new LambdaQueryWrapper<Prescription>()
                .eq(Prescription::getCustomerId, id)
                .orderByDesc(Prescription::getPrescriptionDate)));
        model.addAttribute("sales", saleOrderService.list(new LambdaQueryWrapper<SaleOrder>()
                .eq(SaleOrder::getCustomerId, id)
                .orderByDesc(SaleOrder::getSaleDate)));
        return "customer/detail";
    }

    @PostMapping("/customers/save")
    public String save(@ModelAttribute Customer customer, RedirectAttributes redirectAttributes) {
        customer.setPoints(customer.getPoints() == null ? 0 : customer.getPoints());
        customer.setMemberLevel(StringUtils.hasText(customer.getMemberLevel()) ? customer.getMemberLevel() : "LEVEL1");
        customer.setCreateTime(LocalDateTime.now());
        customer.setUpdateTime(LocalDateTime.now());
        customerService.save(customer);
        redirectAttributes.addFlashAttribute("success", "客户新增成功");
        return "redirect:/customers";
    }

    @PostMapping("/customers/update")
    public String update(@ModelAttribute Customer customer, RedirectAttributes redirectAttributes) {
        customer.setUpdateTime(LocalDateTime.now());
        customerService.updateById(customer);
        redirectAttributes.addFlashAttribute("success", "客户修改成功");
        return "redirect:/customers";
    }

    @PostMapping("/customers/delete/{id}")
    public String delete(@PathVariable("id") Long id, RedirectAttributes redirectAttributes) {
        try {
            customerService.removeById(id);
            redirectAttributes.addFlashAttribute("success", "客户已删除");
        } catch (Exception ex) {
            redirectAttributes.addFlashAttribute("error", "客户存在验光、销售或售后记录，不能直接删除");
        }
        return "redirect:/customers";
    }
}
