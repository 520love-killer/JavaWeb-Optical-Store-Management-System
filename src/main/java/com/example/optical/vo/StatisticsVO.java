package com.example.optical.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Data
public class StatisticsVO {

    private List<NameValue> hotProducts = new ArrayList<>();
    private List<NameValue> categorySales = new ArrayList<>();
    private List<NameValue> paymentSales = new ArrayList<>();

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class NameValue {
        private String name;
        private BigDecimal value;
    }
}
