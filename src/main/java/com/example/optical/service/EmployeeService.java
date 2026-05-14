package com.example.optical.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.example.optical.dto.LoginDTO;
import com.example.optical.dto.RegisterDTO;
import com.example.optical.entity.Employee;

public interface EmployeeService extends IService<Employee> {

    Employee login(LoginDTO loginDTO);

    void register(RegisterDTO registerDTO);
}
