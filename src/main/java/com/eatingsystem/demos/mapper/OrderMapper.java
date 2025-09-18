package com.eatingsystem.demos.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.eatingsystem.demos.entry.orders;

public interface OrderMapper extends BaseMapper<orders> {
    void deleteOrder(orders orders);
}
