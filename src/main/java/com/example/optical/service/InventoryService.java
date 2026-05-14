package com.example.optical.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.example.optical.entity.Inventory;
import com.example.optical.vo.InventoryWarningVO;

import java.time.LocalDate;
import java.util.List;

public interface InventoryService extends IService<Inventory> {

    List<InventoryWarningVO> lowStockWarnings();

    List<InventoryWarningVO> nearExpiryWarnings();

    void stockIn(Long productId, String batchNo, Integer quantity, LocalDate expiryDate, String location);

    void stockOut(Long inventoryId, Integer quantity);

    void inventoryCheck(Long inventoryId, Integer quantity, String status);

    void deductStock(Long productId, Integer quantity);

    Long totalQuantity();

    void clearInventoryCache();
}
