package com.example.optical.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.optical.entity.Inventory;
import com.example.optical.mapper.InventoryMapper;
import com.example.optical.service.InventoryService;
import com.example.optical.utils.DateUtil;
import com.example.optical.utils.RedisUtil;
import com.example.optical.vo.InventoryWarningVO;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class InventoryServiceImpl extends ServiceImpl<InventoryMapper, Inventory> implements InventoryService {

    private final InventoryMapper inventoryMapper;
    private final RedisUtil redisUtil;

    @Value("${optical.redis.cache-expire-seconds:300}")
    private long cacheExpireSeconds;

    @Override
    public List<InventoryWarningVO> lowStockWarnings() {
        String key = "inventory:warning:low";
        List<InventoryWarningVO> cached = redisUtil.get(key, List.class);
        if (cached != null) {
            return cached;
        }
        List<InventoryWarningVO> warnings = inventoryMapper.selectLowStockWarnings();
        redisUtil.set(key, warnings, cacheExpireSeconds);
        return warnings;
    }

    @Override
    public List<InventoryWarningVO> nearExpiryWarnings() {
        String key = "inventory:warning:expiry";
        List<InventoryWarningVO> cached = redisUtil.get(key, List.class);
        if (cached != null) {
            return cached;
        }
        List<InventoryWarningVO> warnings = inventoryMapper.selectNearExpiryWarnings(DateUtil.thirtyDaysLater());
        redisUtil.set(key, warnings, cacheExpireSeconds);
        return warnings;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void stockIn(Long productId, String batchNo, Integer quantity, LocalDate expiryDate, String location) {
        if (quantity == null || quantity <= 0) {
            throw new IllegalArgumentException("入库数量必须大于 0");
        }
        String finalBatchNo = StringUtils.hasText(batchNo) ? batchNo : "DEFAULT";
        Inventory inventory = getOne(new LambdaQueryWrapper<Inventory>()
                .eq(Inventory::getProductId, productId)
                .eq(Inventory::getBatchNo, finalBatchNo)
                .last("LIMIT 1"));
        if (inventory == null) {
            inventory = new Inventory();
            inventory.setProductId(productId);
            inventory.setBatchNo(finalBatchNo);
            inventory.setQuantity(quantity);
            inventory.setExpiryDate(expiryDate);
            inventory.setInDate(LocalDate.now());
            inventory.setLocation(StringUtils.hasText(location) ? location : "默认库位");
            inventory.setStatus(resolveInventoryStatus(quantity, expiryDate));
            inventory.setCreateTime(LocalDateTime.now());
            inventory.setUpdateTime(LocalDateTime.now());
            save(inventory);
        } else {
            inventory.setQuantity(inventory.getQuantity() + quantity);
            if (expiryDate != null) {
                inventory.setExpiryDate(expiryDate);
            }
            if (StringUtils.hasText(location)) {
                inventory.setLocation(location);
            }
            inventory.setStatus(resolveInventoryStatus(inventory.getQuantity(), inventory.getExpiryDate()));
            inventory.setUpdateTime(LocalDateTime.now());
            updateById(inventory);
        }
        clearInventoryCache();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void stockOut(Long inventoryId, Integer quantity) {
        if (quantity == null || quantity <= 0) {
            throw new IllegalArgumentException("出库数量必须大于 0");
        }
        Inventory inventory = getById(inventoryId);
        if (inventory == null) {
            throw new IllegalArgumentException("库存记录不存在");
        }
        if (inventory.getQuantity() < quantity) {
            throw new IllegalArgumentException("库存不足");
        }
        inventory.setQuantity(inventory.getQuantity() - quantity);
        inventory.setStatus(resolveInventoryStatus(inventory.getQuantity(), inventory.getExpiryDate()));
        inventory.setUpdateTime(LocalDateTime.now());
        updateById(inventory);
        clearInventoryCache();
    }

    @Override
    public void inventoryCheck(Long inventoryId, Integer quantity, String status) {
        Inventory inventory = getById(inventoryId);
        if (inventory == null) {
            throw new IllegalArgumentException("库存记录不存在");
        }
        inventory.setQuantity(quantity);
        inventory.setStatus(StringUtils.hasText(status) ? status : resolveInventoryStatus(quantity, inventory.getExpiryDate()));
        inventory.setUpdateTime(LocalDateTime.now());
        updateById(inventory);
        clearInventoryCache();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deductStock(Long productId, Integer quantity) {
        if (quantity == null || quantity <= 0) {
            throw new IllegalArgumentException("扣减数量必须大于 0");
        }
        List<Inventory> inventories = list(new LambdaQueryWrapper<Inventory>()
                .eq(Inventory::getProductId, productId)
                .ne(Inventory::getStatus, "FROZEN")
                .gt(Inventory::getQuantity, 0)
                .orderByAsc(Inventory::getExpiryDate)
                .orderByAsc(Inventory::getInventoryId));
        int available = inventories.stream().mapToInt(Inventory::getQuantity).sum();
        if (available < quantity) {
            throw new IllegalArgumentException("商品库存不足，当前可用库存：" + available);
        }
        int remain = quantity;
        for (Inventory inventory : inventories) {
            if (remain <= 0) {
                break;
            }
            int deduct = Math.min(remain, inventory.getQuantity());
            inventory.setQuantity(inventory.getQuantity() - deduct);
            inventory.setStatus(resolveInventoryStatus(inventory.getQuantity(), inventory.getExpiryDate()));
            inventory.setUpdateTime(LocalDateTime.now());
            updateById(inventory);
            remain -= deduct;
        }
        clearInventoryCache();
    }

    @Override
    public Long totalQuantity() {
        return inventoryMapper.selectInventoryTotal();
    }

    @Override
    public void clearInventoryCache() {
        redisUtil.delete("inventory:warning:low");
        redisUtil.delete("inventory:warning:expiry");
    }

    private String resolveInventoryStatus(Integer quantity, LocalDate expiryDate) {
        if (expiryDate != null && !expiryDate.isAfter(DateUtil.thirtyDaysLater())) {
            return "NEAR_EXPIRY";
        }
        return "NORMAL";
    }
}
