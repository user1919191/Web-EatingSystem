package com.eatingsystem.demos.entry.dto.dish;

import lombok.Data;

@Data
public class DishViewResponse {
    private String dishid;
    private String dishname;
    private String dishcomment;
    private String categoryid;
    private int dishstatus;
    private double dishCount;
    private Double dishprice;
}
