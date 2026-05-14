package com.example.optical.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.optical.entity.Customer;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface CustomerMapper extends BaseMapper<Customer> {
}
