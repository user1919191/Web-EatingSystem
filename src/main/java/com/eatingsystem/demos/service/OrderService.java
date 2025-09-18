package com.eatingsystem.demos.service;


import com.baomidou.mybatisplus.extension.service.IService;
import com.eatingsystem.demos.entry.orders;

public interface OrderService  extends IService<orders> {
    public void DishCount(orders Order);
}
