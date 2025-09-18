package com.eatingsystem.demos.entry;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class Businesses {
    @TableId(type = IdType.ASSIGN_ID)
    private String businessId;
    private String businessData;
    private BigDecimal restaurantTodayAmount;
    private BigDecimal restaurantWeekAmount;
    private BigDecimal totalAmount;
}
