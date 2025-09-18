package com.eatingsystem.demos.entry;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class orders {
    @TableId(type = IdType.ASSIGN_ID)
    private String orderid;
    private LocalDateTime ordertime;
    private Integer paymentstatus = 0;
    private BigDecimal paymoney;
    private String disheslist;
    private String userid;
    private String tableid;
    private String Ordercomment;
}
