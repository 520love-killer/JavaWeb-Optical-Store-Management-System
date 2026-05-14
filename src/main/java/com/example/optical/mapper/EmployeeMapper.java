package com.example.optical.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.optical.entity.Employee;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface EmployeeMapper extends BaseMapper<Employee> {
}
