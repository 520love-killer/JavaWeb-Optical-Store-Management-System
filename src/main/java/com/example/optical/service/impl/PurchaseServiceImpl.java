package com.example.optical.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.optical.dto.PurchaseCreateDTO;
import com.example.optical.dto.PurchaseItemDTO;
import com.example.optical.entity.Employee;
import com.example.optical.entity.Product;
import com.example.optical.entity.PurchaseOrder;
import com.example.optical.entity.PurchaseOrderDetail;
import com.example.optical.mapper.PurchaseOrderMapper;
import com.example.optical.service.InventoryService;
import com.example.optical.service.ProductService;
import com.example.optical.service.PurchaseService;
import com.example.optical.utils.RedisUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class PurchaseServiceImpl extends ServiceImpl<PurchaseOrderMapper, PurchaseOrder> implements PurchaseService {

    private final ProductService productService;
    private final InventoryService inventoryService;
    private final com.example.optical.mapper.PurchaseOrderDetailMapper purchaseOrderDetailMapper;
    private final RedisUtil redisUtil;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createPurchase(PurchaseCreateDTO dto, Employee employee) {
        List<PurchaseItemDTO> items = dto.getItems().stream()
                .filter(item -> item.getProductId() != null && item.getQuantity() != null && item.getQuantity() > 0)
                .toList();
        if (items.isEmpty()) {
            throw new IllegalArgumentException("至少选择一个采购商品");
        }

        BigDecimal totalAmount = BigDecimal.ZERO;
        for (PurchaseItemDTO item : items) {
            Product product = productService.getById(item.getProductId());
            if (product == null || !"ACTIVE".equals(product.getStatus())) {
                throw new IllegalArgumentException("采购商品不存在或已禁用");
            }
            totalAmount = totalAmount.add(item.getPurchasePrice().multiply(BigDecimal.valueOf(item.getQuantity())));
        }

        PurchaseOrder order = new PurchaseOrder();
        order.setSupplierId(dto.getSupplierId());
        order.setEmployeeId(employee.getEmployeeId());
        order.setPurchaseDate(LocalDateTime.now());
        order.setTotalAmount(totalAmount);
        order.setStatus("STORED");
        order.setCreateTime(LocalDateTime.now());
        order.setUpdateTime(LocalDateTime.now());
        save(order);

        for (PurchaseItemDTO item : items) {
            PurchaseOrderDetail detail = new PurchaseOrderDetail();
            detail.setPurchaseId(order.getPurchaseId());
            detail.setProductId(item.getProductId());
            detail.setQuantity(item.getQuantity());
            detail.setPurchasePrice(item.getPurchasePrice());
            detail.setSubtotal(item.getPurchasePrice().multiply(BigDecimal.valueOf(item.getQuantity())));
            purchaseOrderDetailMapper.insert(detail);

            inventoryService.stockIn(
                    item.getProductId(),
                    item.getBatchNo(),
                    item.getQuantity(),
                    item.getExpiryDate(),
                    item.getLocation()
            );
        }

        redisUtil.delete("stats:dashboard");
        redisUtil.delete("stats:charts");
        inventoryService.clearInventoryCache();
        return order.getPurchaseId();
    }
}
