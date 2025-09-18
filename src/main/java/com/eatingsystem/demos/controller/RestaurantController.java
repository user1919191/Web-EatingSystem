package com.eatingsystem.demos.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.eatingsystem.demos.common.BaseResponse;
import com.eatingsystem.demos.common.ErrorCode;
import com.eatingsystem.demos.common.ResultUtil;
import com.eatingsystem.demos.entry.dto.restaurant.RestaurantUpdateRequest;
import com.eatingsystem.demos.entry.restaurants;
import com.eatingsystem.demos.exception.BusinessException;
import com.eatingsystem.demos.exception.ThrowUtil;
import com.eatingsystem.demos.service.RestaurantService;
import com.graphbuilder.org.apache.harmony.awt.gl.Crossing;
import org.springframework.beans.BeanUtils;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import javax.management.Query;
import java.util.List;

@RestController
@RequestMapping("/restaurant")

public class RestaurantController {

    @Resource
    private RestaurantService restaurantService;

//    @PostMapping("/add")    //添加
//    public BaseResponse<Boolean> add(@RequestBody RestaurantAddRequest restaurantRequest){
//        ThrowUtil.throwIf(restaurantRequest == null,new BusinessException(ErrorCode.PARAMS_ERROR,"传入参数为空"));
//        if(restaurantRequest.getRestaurantname() == null || restaurantRequest.getRestaurantstatus() <0 || restaurantRequest.getRestaurantstatus() >1  ){
//            ThrowUtil.throwIf(true,new BusinessException(ErrorCode.PARAMS_ERROR,"传入参数错误"));
//        }
//        //存入数据库
//        restaurant restaurant = new restaurant();
//        BeanUtils.copyProperties(restaurantRequest, restaurant);
//        boolean save = restaurantService.save(restaurant);
//        if (!save){
//            ThrowUtil.throwIf(true,new BusinessException(ErrorCode.OPERATION_ERROR,"添加是失败"));
//        }
//        //返回数据
//        return ResultUtil.success(save);
//    }

    @PostMapping("/update")        //更新
    public BaseResponse<Boolean> Update(@RequestBody RestaurantUpdateRequest restaurantUpdateRequest){
        ThrowUtil.throwIf(restaurantUpdateRequest == null,new BusinessException(ErrorCode.PARAMS_ERROR,"传入参数为空"));
        if(restaurantUpdateRequest.getRestaurantcomment() == null || restaurantUpdateRequest.getRestaurantname() == null || restaurantUpdateRequest.getRestaurantstatus() <0 || restaurantUpdateRequest.getRestaurantstatus() >1  ){
            ThrowUtil.throwIf(true,new BusinessException(ErrorCode.PARAMS_ERROR,"传入参数错误"));
        }
        QueryWrapper<restaurants> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("restaurantname",restaurantUpdateRequest.getRestaurantname());
        restaurants restaurants = restaurantService.getOne(queryWrapper);
        BeanUtils.copyProperties(restaurantUpdateRequest, restaurants);
        //存入数据库
        boolean update = restaurantService.updateById(restaurants);
        if (!update){
            ThrowUtil.throwIf(true,new BusinessException(ErrorCode.OPERATION_ERROR,"信息更新失败"));
        }
        return ResultUtil.success(update);
    }
    @PostMapping("/Enquiries")  //查询
    public BaseResponse<restaurants> Enquiries(){
        // 根据名称查询餐厅信息
        List<restaurants> list = restaurantService.list();
        restaurants restaurants = list.get(0);

        if (restaurants == null) {
            ThrowUtil.throwIf(true, new BusinessException(ErrorCode.NOT_FOUND, "未找到该餐厅信息"));
        }

        // 返回查询结果
        return ResultUtil.success(restaurants);
    }
}
