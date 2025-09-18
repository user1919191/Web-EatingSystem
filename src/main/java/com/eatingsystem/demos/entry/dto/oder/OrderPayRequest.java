package com.eatingsystem.demos.entry.dto.oder;

import lombok.Data;

@Data
public class OrderPayRequest {
    String orderID;
    int status;
}
