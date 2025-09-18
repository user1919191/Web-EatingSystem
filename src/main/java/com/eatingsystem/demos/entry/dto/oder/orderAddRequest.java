package com.eatingsystem.demos.entry.dto.oder;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class orderAddRequest {
    private String orderid;
    private LocalDateTime ordertime;
    private Integer paymentstatus;
    private BigDecimal paymoney;
    private List<String> disheslist;
    private String userid;
    private String tableid;
    private String Ordercomment;
}
