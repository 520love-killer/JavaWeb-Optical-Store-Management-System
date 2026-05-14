package com.example.optical.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.optical.entity.Customer;
import com.example.optical.entity.Employee;
import com.example.optical.entity.Prescription;
import com.example.optical.service.CustomerService;
import com.example.optical.service.EmployeeService;
import com.example.optical.service.PrescriptionService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Controller
@RequiredArgsConstructor
public class PrescriptionController {

    private final PrescriptionService prescriptionService;
    private final CustomerService customerService;
    private final EmployeeService employeeService;

    @GetMapping("/prescriptions")
    public String list(@RequestParam(value = "customerId", required = false) Long customerId, Model model) {
        LambdaQueryWrapper<Prescription> wrapper = new LambdaQueryWrapper<Prescription>()
                .orderByDesc(Prescription::getPrescriptionDate)
                .orderByDesc(Prescription::getPrescriptionId);
        if (customerId != null) {
            wrapper.eq(Prescription::getCustomerId, customerId);
        }
        Map<Long, Customer> customerMap = customerService.list().stream()
                .collect(Collectors.toMap(Customer::getCustomerId, Function.identity()));
        Map<Long, Employee> employeeMap = employeeService.list().stream()
                .collect(Collectors.toMap(Employee::getEmployeeId, Function.identity()));
        model.addAttribute("prescriptions", prescriptionService.list(wrapper));
        model.addAttribute("customers", customerMap.values());
        model.addAttribute("employees", employeeMap.values());
        model.addAttribute("customerMap", customerMap);
        model.addAttribute("employeeMap", employeeMap);
        model.addAttribute("customerId", customerId);
        return "prescription/list";
    }

    @PostMapping("/prescriptions/save")
    public String save(@ModelAttribute Prescription prescription, RedirectAttributes redirectAttributes) {
        if (prescription.getPrescriptionDate() == null) {
            prescription.setPrescriptionDate(LocalDate.now());
        }
        prescription.setCreateTime(LocalDateTime.now());
        prescriptionService.save(prescription);
        redirectAttributes.addFlashAttribute("success", "验光记录新增成功");
        return "redirect:/prescriptions";
    }
}
