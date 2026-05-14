package com.example.optical.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.optical.dto.LoginDTO;
import com.example.optical.dto.RegisterDTO;
import com.example.optical.entity.Employee;
import com.example.optical.mapper.EmployeeMapper;
import com.example.optical.service.EmployeeService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;

@Service
public class EmployeeServiceImpl extends ServiceImpl<EmployeeMapper, Employee> implements EmployeeService {

    @Override
    public Employee login(LoginDTO loginDTO) {
        Employee employee = getOne(new LambdaQueryWrapper<Employee>()
                .eq(Employee::getUsername, loginDTO.getUsername())
                .last("LIMIT 1"));
        if (employee == null) {
            throw new IllegalArgumentException("用户不存在");
        }
        if (!"ACTIVE".equals(employee.getStatus())) {
            throw new IllegalArgumentException("账号已被禁用");
        }
        // 课程设计为了降低部署难度使用明文密码；正式项目应使用 BCrypt 加密。
        if (!employee.getPassword().equals(loginDTO.getPassword())) {
            throw new IllegalArgumentException("密码错误");
        }
        employee.setPassword(null);
        return employee;
    }

    @Override
    public void register(RegisterDTO registerDTO) {
        if (!StringUtils.hasText(registerDTO.getEmployeeName())) {
            throw new IllegalArgumentException("姓名不能为空");
        }
        if (!StringUtils.hasText(registerDTO.getUsername())) {
            throw new IllegalArgumentException("用户名不能为空");
        }
        if (!StringUtils.hasText(registerDTO.getPassword())) {
            throw new IllegalArgumentException("密码不能为空");
        }
        if (!registerDTO.getPassword().equals(registerDTO.getConfirmPassword())) {
            throw new IllegalArgumentException("两次输入的密码不一致");
        }
        long exists = count(new LambdaQueryWrapper<Employee>().eq(Employee::getUsername, registerDTO.getUsername()));
        if (exists > 0) {
            throw new IllegalArgumentException("用户名已存在，请换一个用户名");
        }

        Employee employee = new Employee();
        employee.setEmployeeName(registerDTO.getEmployeeName());
        employee.setUsername(registerDTO.getUsername());
        employee.setPassword(registerDTO.getPassword());
        employee.setPhone(registerDTO.getPhone());
        employee.setRole("STAFF");
        employee.setStatus("ACTIVE");
        employee.setCreateTime(LocalDateTime.now());
        employee.setUpdateTime(LocalDateTime.now());
        save(employee);
    }
}
