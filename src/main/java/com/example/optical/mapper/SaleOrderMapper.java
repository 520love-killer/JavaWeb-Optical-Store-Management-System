package com.example.optical.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.optical.entity.SaleOrder;
import com.example.optical.vo.StatisticsVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Mapper
public interface SaleOrderMapper extends BaseMapper<SaleOrder> {

    @Select("""
            SELECT COALESCE(SUM(paid_amount), 0)
            FROM sale_order
            WHERE status = 'PAID' AND sale_date BETWEEN #{start} AND #{end}
            """)
    BigDecimal sumPaidAmount(@Param("start") LocalDateTime start, @Param("end") LocalDateTime end);

    @Select("SELECT COUNT(*) FROM sale_order WHERE status <> 'CANCELLED'")
    Long countValidOrders();

    @Select("""
            SELECT payment_method AS name, COALESCE(SUM(paid_amount), 0) AS value
            FROM sale_order
            WHERE status = 'PAID'
            GROUP BY payment_method
            ORDER BY value DESC
            """)
    List<StatisticsVO.NameValue> selectPaymentSales();
}
