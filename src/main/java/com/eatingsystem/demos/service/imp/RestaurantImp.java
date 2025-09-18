package com.eatingsystem.demos.service.imp;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.eatingsystem.demos.entry.restaurants;
import com.eatingsystem.demos.mapper.RestaurantMapper;
import com.eatingsystem.demos.service.RestaurantService;
import org.springframework.stereotype.Service;

@Service
public class RestaurantImp extends ServiceImpl<RestaurantMapper, restaurants> implements RestaurantService {

    /**
     * 设置餐厅名称
     */
    public boolean setRestaurantName(int restaurantId, String name) {
        restaurants entity = this.getById(restaurantId);
        if (entity != null) {
            entity.setRestaurantname(name);
            return this.updateById(entity);
        }
        return false;
    }

    /**
     * 获取餐厅名称
     */
    public String getRestaurantName(int restaurantId) {
        restaurants entity = this.getById(restaurantId);
        return entity != null ? entity.getRestaurantname() : null;
    }

    /**
     * 设置餐厅图片路径
     */
    public boolean setRestaurantPicture(int restaurantId, String picturePath) {
        restaurants entity = this.getById(restaurantId);
        if (entity != null) {
            entity.setRestaurantpicture(picturePath);
            return this.updateById(entity);
        }
        return false;
    }

    /**
     * 获取餐厅图片路径
     */
    public String getRestaurantPicture(int restaurantId) {
        restaurants entity = this.getById(restaurantId);
        return entity != null ? entity.getRestaurantpicture() : null;
    }

    /**
     * 设置餐厅介绍
     */
    public boolean setRestaurantComment(int restaurantId, String comment) {
        restaurants entity = this.getById(restaurantId);
        if (entity != null) {
            entity.setRestaurantcomment(comment);
            return this.updateById(entity);
        }
        return false;
    }

    /**
     * 获取餐厅介绍
     */
    public String getRestaurantComment(int restaurantId) {
        restaurants entity = this.getById(restaurantId);
        return entity != null ? entity.getRestaurantcomment() : null;
    }

    /**
     * 设置餐厅状态
     */
    public boolean setRestaurantStatus(int restaurantId, int status) {
        if(status != restaurants.StatusOpen && status != restaurants.StatusClosed){
            return false;       //不符合的状态值
        }
        restaurants entity = this.getById(restaurantId);
        if (entity != null) {
            entity.setRestaurantstatus(status);
            return this.updateById(entity);
        }
        return false;
    }

    /**
     * 获取餐厅状态
     */
    public Integer getRestaurantStatus(int restaurantId) {
        restaurants entity = this.getById(restaurantId);
        return entity != null ? entity.getRestaurantstatus() : null; //
    }
}
