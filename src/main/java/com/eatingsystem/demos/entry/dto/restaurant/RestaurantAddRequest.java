package com.eatingsystem.demos.entry.dto.restaurant;

import lombok.Data;

@Data
public class RestaurantAddRequest {
    private String Restaurantname;

    private String Restaurantpicture;

    private String Restaurantcomment;

    private int Restaurantstatus;
}
