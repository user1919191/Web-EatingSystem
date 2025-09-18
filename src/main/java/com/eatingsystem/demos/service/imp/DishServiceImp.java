package com.eatingsystem.demos.service.imp;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.eatingsystem.demos.entry.dishes;
import com.eatingsystem.demos.mapper.DishMapper;
import com.eatingsystem.demos.service.DishService;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ZSetOperations;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class DishServiceImp extends ServiceImpl<DishMapper, dishes> implements DishService {

    @Resource
    private StringRedisTemplate stringRedisTemplate;


    @Override
    public List<dishes> rankDishes() {
        //1.获取菜品
        Set<ZSetOperations.TypedTuple<String>> topDishes = stringRedisTemplate.opsForZSet()
                .reverseRangeWithScores("dishRank", 0, 5);
        List<String> dishRank = topDishes.stream().map(ZSetOperations.TypedTuple::getValue).collect(Collectors.toList());
        List<dishes> dishesList = dishRank.stream().map(dish -> {
            return this.baseMapper.selectById(dish);
        }).collect(Collectors.toList());
        return dishesList;
    }
}
