package com.eatingsystem.demos.entry.dto.dish;

import lombok.Data;

@Data
public class DishRecommendRequest {
    private Long dishid;
    private String dishname;
    private double dishprice;
    private String dishpicture;
    private String dishcomment;
    private String categoryid;
    private int dishstatus;
    private String DishDescription;
}
