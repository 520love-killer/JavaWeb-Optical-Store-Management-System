package com.example.optical.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.optical.entity.Employee;
import com.example.optical.service.EmployeeService;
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
public class EmployeeController {

    private final EmployeeService employeeService;

    @GetMapping("/employees")
    public String list(@RequestParam(value = "keyword", required = false) String keyword, Model model) {
        LambdaQueryWrapper<Employee> wrapper = new LambdaQueryWrapper<Employee>().orderByDesc(Employee::getEmployeeId);
        if (StringUtils.hasText(keyword)) {
            wrapper.and(w -> w.like(Employee::getEmployeeName, keyword).or().like(Employee::getUsername, keyword));
        }
        model.addAttribute("employees", employeeService.list(wrapper));
        model.addAttribute("keyword", keyword);
        return "employee/list";
    }

    @PostMapping("/employees/save")
    public String save(@ModelAttribute Employee employee, RedirectAttributes redirectAttributes) {
        try {
            employee.setStatus(StringUtils.hasText(employee.getStatus()) ? employee.getStatus() : "ACTIVE");
            employee.setCreateTime(LocalDateTime.now());
            employee.setUpdateTime(LocalDateTime.now());
            employeeService.save(employee);
            redirectAttributes.addFlashAttribute("success", "员工新增成功");
        } catch (Exception ex) {
            redirectAttributes.addFlashAttribute("error", "员工新增失败：" + ex.getMessage());
        }
        return "redirect:/employees";
    }

    @PostMapping("/employees/update")
    public String update(@ModelAttribute Employee employee, RedirectAttributes redirectAttributes) {
        employee.setUpdateTime(LocalDateTime.now());
        employeeService.updateById(employee);
        redirectAttributes.addFlashAttribute("success", "员工修改成功");
        return "redirect:/employees";
    }

    @PostMapping("/employees/disable/{id}")
    public String disable(@PathVariable("id") Long id, RedirectAttributes redirectAttributes) {
        Employee employee = employeeService.getById(id);
        if (employee != null) {
            employee.setStatus("DISABLED");
            employee.setUpdateTime(LocalDateTime.now());
            employeeService.updateById(employee);
        }
        redirectAttributes.addFlashAttribute("success", "员工已禁用");
        return "redirect:/employees";
    }
}
