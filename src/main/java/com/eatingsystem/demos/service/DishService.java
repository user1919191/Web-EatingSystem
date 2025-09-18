package com.eatingsystem.demos.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.eatingsystem.demos.entry.dishes;

import java.util.List;

public interface DishService extends IService<dishes> {

    public List<dishes> rankDishes();
}
