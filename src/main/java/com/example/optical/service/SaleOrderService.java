package com.example.optical.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.example.optical.dto.SaleOrderCreateDTO;
import com.example.optical.entity.Employee;
import com.example.optical.entity.SaleOrder;
import com.example.optical.vo.SaleOrderDetailVO;

public interface SaleOrderService extends IService<SaleOrder> {

    Long createSaleOrder(SaleOrderCreateDTO dto, Employee employee);

    SaleOrderDetailVO detail(Long saleId);

    void cancel(Long saleId);
}
