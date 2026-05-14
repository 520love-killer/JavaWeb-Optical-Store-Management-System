package com.example.optical.vo;

import com.example.optical.entity.SaleOrder;
import com.example.optical.entity.SaleOrderDetail;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
public class SaleOrderDetailVO {

    private SaleOrder order;
    private String customerName;
    private String employeeName;
    private List<SaleOrderDetail> details = new ArrayList<>();
}
