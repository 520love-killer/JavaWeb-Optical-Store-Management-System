package com.example.optical.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.optical.entity.SaleOrderDetail;
import com.example.optical.vo.StatisticsVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface SaleOrderDetailMapper extends BaseMapper<SaleOrderDetail> {

    @Select("""
            SELECT d.product_name AS name, COALESCE(SUM(d.quantity), 0) AS value
            FROM sale_order_detail d
            JOIN sale_order o ON o.sale_id = d.sale_id
            WHERE o.status = 'PAID'
            GROUP BY d.product_id, d.product_name
            ORDER BY value DESC
            LIMIT 10
            """)
    List<StatisticsVO.NameValue> selectHotProducts();

    @Select("""
            SELECT p.category AS name, COALESCE(SUM(d.subtotal), 0) AS value
            FROM sale_order_detail d
            JOIN sale_order o ON o.sale_id = d.sale_id
            JOIN product p ON p.product_id = d.product_id
            WHERE o.status = 'PAID'
            GROUP BY p.category
            ORDER BY value DESC
            """)
    List<StatisticsVO.NameValue> selectCategorySales();
}
