package com.eatingsystem.demos.service.imp;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.eatingsystem.demos.entry.orders;
import com.eatingsystem.demos.mapper.OrderMapper;
import com.eatingsystem.demos.service.OrderService;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class OrderServiceImp extends ServiceImpl<OrderMapper, orders> implements OrderService {


    @Resource
    private StringRedisTemplate stringRedisTemplate;

    /**
     * 菜品统计榜单
     * @param
     */
    @Override
    public void DishCount(orders Order){
        String disheString = Order.getDisheslist();
        List<String> dishList = StrUtil.split(disheString, ',');
        dishList.stream().forEach(dish -> {
            stringRedisTemplate.opsForZSet().add("dishCount",dish,1);
        });
    }
}
