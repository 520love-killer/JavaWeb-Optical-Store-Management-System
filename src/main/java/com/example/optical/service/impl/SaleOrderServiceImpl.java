package com.example.optical.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.optical.dto.SaleOrderCreateDTO;
import com.example.optical.dto.SaleOrderItemDTO;
import com.example.optical.entity.Customer;
import com.example.optical.entity.Employee;
import com.example.optical.entity.Product;
import com.example.optical.entity.SaleOrder;
import com.example.optical.entity.SaleOrderDetail;
import com.example.optical.mapper.SaleOrderMapper;
import com.example.optical.service.CustomerService;
import com.example.optical.service.InventoryService;
import com.example.optical.service.ProductService;
import com.example.optical.service.SaleOrderService;
import com.example.optical.utils.RedisUtil;
import com.example.optical.vo.SaleOrderDetailVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

@Service
@RequiredArgsConstructor
public class SaleOrderServiceImpl extends ServiceImpl<SaleOrderMapper, SaleOrder> implements SaleOrderService {

    private final ProductService productService;
    private final InventoryService inventoryService;
    private final CustomerService customerService;
    private final com.example.optical.mapper.SaleOrderDetailMapper saleOrderDetailMapper;
    private final com.example.optical.mapper.EmployeeMapper employeeMapper;
    private final RedisUtil redisUtil;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createSaleOrder(SaleOrderCreateDTO dto, Employee employee) {
        String submitKey = "submit:sale:" + dto.getSubmitToken();
        if (!Boolean.TRUE.equals(redisUtil.delete(submitKey))) {
            throw new IllegalArgumentException("请不要重复提交订单，请刷新页面后重试");
        }

        List<SaleOrderItemDTO> items = dto.getItems().stream()
                .filter(item -> item.getProductId() != null && item.getQuantity() != null && item.getQuantity() > 0)
                .toList();
        if (items.isEmpty()) {
            throw new IllegalArgumentException("至少选择一个商品");
        }

        BigDecimal totalAmount = BigDecimal.ZERO;
        for (SaleOrderItemDTO item : items) {
            Product product = productService.getById(item.getProductId());
            if (product == null || !"ACTIVE".equals(product.getStatus())) {
                throw new IllegalArgumentException("商品不存在或已禁用");
            }
            totalAmount = totalAmount.add(product.getSalePrice().multiply(BigDecimal.valueOf(item.getQuantity())));
        }

        BigDecimal discount = dto.getDiscount() == null ? BigDecimal.ZERO : dto.getDiscount();
        BigDecimal paidAmount = totalAmount.subtract(discount);
        if (paidAmount.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("优惠金额不能大于订单总额");
        }

        SaleOrder order = new SaleOrder();
        order.setCustomerId(dto.getCustomerId());
        order.setEmployeeId(employee.getEmployeeId());
        order.setSaleDate(LocalDateTime.now());
        order.setTotalAmount(totalAmount);
        order.setDiscount(discount);
        order.setPaidAmount(paidAmount);
        order.setPaymentMethod(dto.getPaymentMethod());
        order.setStatus("PAID");
        order.setCreateTime(LocalDateTime.now());
        order.setUpdateTime(LocalDateTime.now());
        save(order);

        for (SaleOrderItemDTO item : items) {
            Product product = productService.getById(item.getProductId());
            inventoryService.deductStock(item.getProductId(), item.getQuantity());

            SaleOrderDetail detail = new SaleOrderDetail();
            detail.setSaleId(order.getSaleId());
            detail.setProductId(product.getProductId());
            detail.setProductName(product.getProductName());
            detail.setQuantity(item.getQuantity());
            detail.setUnitPrice(product.getSalePrice());
            detail.setSubtotal(product.getSalePrice().multiply(BigDecimal.valueOf(item.getQuantity())));
            saleOrderDetailMapper.insert(detail);
        }

        Customer customer = customerService.getById(dto.getCustomerId());
        if (customer != null) {
            int points = customer.getPoints() == null ? 0 : customer.getPoints();
            customer.setPoints(points + paidAmount.intValue());
            customer.setUpdateTime(LocalDateTime.now());
            customerService.updateById(customer);
        }

        redisUtil.delete("stats:dashboard");
        redisUtil.delete("stats:charts");
        inventoryService.clearInventoryCache();
        return order.getSaleId();
    }

    @Override
    public SaleOrderDetailVO detail(Long saleId) {
        SaleOrder order = getById(saleId);
        if (order == null) {
            throw new IllegalArgumentException("销售订单不存在");
        }
        SaleOrderDetailVO vo = new SaleOrderDetailVO();
        vo.setOrder(order);

        Customer customer = customerService.getById(order.getCustomerId());
        if (customer != null) {
            vo.setCustomerName(customer.getCustomerName());
        }
        Employee employee = employeeMapper.selectById(order.getEmployeeId());
        if (employee != null) {
            vo.setEmployeeName(employee.getEmployeeName());
        }
        List<SaleOrderDetail> details = saleOrderDetailMapper.selectList(new LambdaQueryWrapper<SaleOrderDetail>()
                .eq(SaleOrderDetail::getSaleId, saleId));
        vo.setDetails(details);
        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void cancel(Long saleId) {
        SaleOrder order = getById(saleId);
        if (order == null) {
            throw new IllegalArgumentException("销售订单不存在");
        }
        if (Objects.equals(order.getStatus(), "CANCELLED")) {
            return;
        }
        order.setStatus("CANCELLED");
        order.setUpdateTime(LocalDateTime.now());
        updateById(order);
        redisUtil.delete("stats:dashboard");
        redisUtil.delete("stats:charts");
    }
}
