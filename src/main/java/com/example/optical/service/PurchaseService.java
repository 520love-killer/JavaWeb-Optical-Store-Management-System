package com.example.optical.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.example.optical.dto.PurchaseCreateDTO;
import com.example.optical.entity.Employee;
import com.example.optical.entity.PurchaseOrder;

public interface PurchaseService extends IService<PurchaseOrder> {

    Long createPurchase(PurchaseCreateDTO dto, Employee employee);
}
