package com.eatingsystem.demos.entry.dto.oder;

import com.eatingsystem.demos.entry.dishes;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class orderCheckDto {
    private String orderid;
    private String Ordercomment;
}
