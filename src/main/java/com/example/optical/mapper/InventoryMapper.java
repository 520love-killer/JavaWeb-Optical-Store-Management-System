package com.example.optical.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.optical.entity.Inventory;
import com.example.optical.vo.InventoryWarningVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDate;
import java.util.List;

@Mapper
public interface InventoryMapper extends BaseMapper<Inventory> {

    @Select("""
            SELECT i.inventory_id, i.product_id, p.product_code, p.product_name, p.brand, p.category,
                   i.batch_no, i.quantity, i.expiry_date, i.location
            FROM inventory i
            JOIN product p ON p.product_id = i.product_id
            WHERE i.quantity <= 5 AND p.status = 'ACTIVE'
            ORDER BY i.quantity ASC, i.inventory_id DESC
            """)
    List<InventoryWarningVO> selectLowStockWarnings();

    @Select("""
            SELECT i.inventory_id, i.product_id, p.product_code, p.product_name, p.brand, p.category,
                   i.batch_no, i.quantity, i.expiry_date, i.location
            FROM inventory i
            JOIN product p ON p.product_id = i.product_id
            WHERE i.expiry_date IS NOT NULL
              AND i.expiry_date <= #{warningDate}
              AND i.quantity > 0
              AND p.status = 'ACTIVE'
            ORDER BY i.expiry_date ASC, i.inventory_id DESC
            """)
    List<InventoryWarningVO> selectNearExpiryWarnings(LocalDate warningDate);

    @Select("SELECT COALESCE(SUM(quantity), 0) FROM inventory")
    Long selectInventoryTotal();
}
