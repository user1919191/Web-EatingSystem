package com.eatingsystem.demos.controller;



import com.alibaba.dashscope.aigc.generation.GenerationParam;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.eatingsystem.demos.common.BaseResponse;
import com.eatingsystem.demos.common.DeleteRequest;
import com.eatingsystem.demos.common.ErrorCode;
import com.eatingsystem.demos.common.ResultUtil;
import com.eatingsystem.demos.entry.dishes;
import com.eatingsystem.demos.entry.dto.dish.DishAddRequest;
import com.eatingsystem.demos.entry.dto.dish.DishViewResponse;
import com.eatingsystem.demos.exception.BusinessException;
import com.eatingsystem.demos.exception.ThrowUtil;
import com.eatingsystem.demos.service.DishService;
import dev.langchain4j.agent.tool.P;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/dish")
@Slf4j
public class DishController {
    @Resource
    private DishService dishService;

    @Resource
    private StringRedisTemplate stringRedisTemplate;

    @PostMapping("/add")
    public BaseResponse<Boolean> addDish(@RequestBody DishAddRequest dishAddRequest, HttpServletRequest httpServletRequest){
        ThrowUtil.throwIf(dishAddRequest == null ||httpServletRequest == null , ErrorCode.PARAMS_ERROR,"传入参数为空");
        ThrowUtil.throwIf(dishAddRequest.getDishname().length() < 2 || dishAddRequest.getDishname().length() > 20, ErrorCode.PARAMS_ERROR,"菜品名称格式错误");
        ThrowUtil.throwIf(dishAddRequest.getDishcomment().length() >100 , ErrorCode.PARAMS_ERROR,"菜品描述格式错误");
        ThrowUtil.throwIf(dishAddRequest.getDishprice() <= 0 , ErrorCode.PARAMS_ERROR,"菜品价格格式错误");
        dishes dishes = new dishes();
        BeanUtils.copyProperties(dishAddRequest, dishes);
        boolean save = dishService.save(dishes);
        if(!save){
            throw new BusinessException(ErrorCode.SYSTEM_ERROR,"添加菜品失败");
        }
        return ResultUtil.success(save);
    }

    @PostMapping("/delete")
    public BaseResponse<Boolean> deleteDish(@RequestBody DeleteRequest deleteRequest){
        ThrowUtil.throwIf(deleteRequest.getId() == null , ErrorCode.PARAMS_ERROR,"传入参数为空");
        ThrowUtil.throwIf(deleteRequest.getId() <= 0 , ErrorCode.PARAMS_ERROR,"菜品ID不合法");
        boolean IsDelete = dishService.removeById(deleteRequest.getId().toString());
        if(!IsDelete){
            throw new BusinessException(ErrorCode.SYSTEM_ERROR,"删除菜品失败");
        }
        return ResultUtil.success(IsDelete);
    }

    @PostMapping("/update")
    public BaseResponse<Boolean> updateDish(@RequestBody DishAddRequest dishAddRequest, HttpServletRequest httpServletRequest){
        ThrowUtil.throwIf(dishAddRequest == null ||httpServletRequest == null , ErrorCode.PARAMS_ERROR,"传入参数为空");
        ThrowUtil.throwIf(dishAddRequest.getDishname().length() < 4 || dishAddRequest.getDishname().length() > 20, ErrorCode.PARAMS_ERROR,"菜品名称格式错误");
        ThrowUtil.throwIf(dishAddRequest.getDishcomment().length() >100 , ErrorCode.PARAMS_ERROR,"菜品描述格式错误");
        ThrowUtil.throwIf(dishAddRequest.getDishprice() <= 0 , ErrorCode.PARAMS_ERROR,"菜品价格格式错误");
        dishes dishes = new dishes();
        BeanUtils.copyProperties(dishAddRequest, dishes);
        boolean IsUpdate = dishService.updateById(dishes);
        if(!IsUpdate){
        throw new BusinessException(ErrorCode.SYSTEM_ERROR,"更新菜品失败");
        }
        return ResultUtil.success(IsUpdate);
    }

    @PostMapping("/get")
    public BaseResponse<dishes> getDish(Long id){
        ThrowUtil.throwIf(id == null || id <= 0 , ErrorCode.PARAMS_ERROR,"菜品ID不合法");
        dishes dishes = dishService.getById(id);
        if(dishes == null){
            throw new BusinessException(ErrorCode.SYSTEM_ERROR,"查询菜品失败");
        }
        return ResultUtil.success(dishes);
    }

    @PostMapping("/list")
    public BaseResponse<List<dishes>> listDish(){
        List<dishes> list = dishService.list();
        return ResultUtil.success(list);
    }

    @PostMapping("/get/cateId")
    public BaseResponse<List<dishes>> getDishByCateId(String cateId){
        ThrowUtil.throwIf(cateId == null , ErrorCode.PARAMS_ERROR,"菜品分类ID不合法");
        QueryWrapper<dishes> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("categoryid",cateId);
        List<dishes> list = dishService.list(queryWrapper);
        return ResultUtil.success(list);
    }

    @PostMapping("/select/like")
    public BaseResponse<List<dishes>> selectDishLike(String dishName){
        ThrowUtil.throwIf(StringUtils.isBlank(dishName) , ErrorCode.PARAMS_ERROR,"菜品名称不能为空");
        QueryWrapper<dishes> queryWrapper = new QueryWrapper<>();
        queryWrapper.like("dishname",dishName).or().like("dishcomment",dishName);
        List<dishes> list = dishService.list(queryWrapper);
        return ResultUtil.success(list);
    }

    @PostMapping("/rank/dish")
    public BaseResponse<List<dishes>> rankDish(){
        Set<String> stringSet = stringRedisTemplate.opsForZSet().reverseRange("dishCount", 0, 4);
        List<dishes> dishesList = new ArrayList<>();
        int count = 5;
        
        // 先从Redis获取排行榜数据
        if(stringSet != null && !stringSet.isEmpty()){
             List<dishes> redisDishes = stringSet.stream().map(dish ->{
                QueryWrapper<dishes> queryWrapper = new QueryWrapper<>();
                queryWrapper.eq("dishid",dish);
                return dishService.getOne(queryWrapper);
            }).filter(Objects::nonNull).collect(Collectors.toList());
             dishesList.addAll(redisDishes);
        }

        // 不足5条，从数据库随机补充
        if(dishesList.size() < count){
            int needCount = count - dishesList.size();
            Set<String> existingIds = dishesList.stream()
                .map(dishes::getDishid)
                .collect(Collectors.toSet());
            QueryWrapper<dishes> queryWrapper = new QueryWrapper<>();
            if(!existingIds.isEmpty()){
                queryWrapper.notIn("dishid", existingIds);
            }
            queryWrapper.last("ORDER BY RAND() LIMIT " + needCount);
            List<dishes> randomDishes = dishService.list(queryWrapper);
            
            dishesList.addAll(randomDishes);
        }

        return ResultUtil.success(dishesList);
    }

    /**
     * 清空排行榜数据
     * @return
     */
    @PostMapping("/rank/clear")
    public BaseResponse<Boolean> clearRankData(){
        Boolean result = stringRedisTemplate.delete("dishCount");
        return ResultUtil.success(result);
    }

    /**
     * 排行榜展示
     * @return
     */
    @PostMapping("/rank/view")
    public BaseResponse<List<DishViewResponse>> rankView(){
        List<dishes> data = this.rankDish().getData();
        List<DishViewResponse> dishViewList = new ArrayList<>();
        dishViewList = data.stream().map(dish -> {
            DishViewResponse dishViewResponse = new DishViewResponse();
            BeanUtils.copyProperties(dish, dishViewResponse);
            Double score = stringRedisTemplate.opsForZSet().score("dishCount", dish.getDishid());
            double dishCount = (score != null ? score : 0.0) * dish.getDishprice();
            dishViewResponse.setDishCount(dishCount);
            dishViewResponse.setDishprice(dish.getDishprice());
            return dishViewResponse;
        }).filter(Objects::nonNull).collect(Collectors.toUnmodifiableList());

        return ResultUtil.success(dishViewList);
    }

    @PostMapping("/uv")
    public BaseResponse<Long> uv(@RequestBody List<String> uvs){
        uvs.stream().forEach(uv ->{
            stringRedisTemplate.opsForHyperLogLog().add("uv", uv);
        });
        return ResultUtil.success(stringRedisTemplate.opsForHyperLogLog().size("uv"));
    }
}
