package com.eatingsystem.demos.entry.VO;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class BusinessVO {
    private String businessId;
    private String businessData;
    private double restaurantTodayAmount;
    private double restaurantWeekAmount;
    private double totalAmount;
}
