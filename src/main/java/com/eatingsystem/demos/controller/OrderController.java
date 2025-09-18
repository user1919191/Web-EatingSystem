package com.eatingsystem.demos.controller;


import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;

import com.eatingsystem.demos.common.BaseResponse;
import com.eatingsystem.demos.common.ErrorCode;
import com.eatingsystem.demos.common.ResultUtil;
import com.eatingsystem.demos.entry.VO.BusinessVO;
import com.eatingsystem.demos.entry.VO.orderVO;
import com.eatingsystem.demos.entry.dishes;
import com.eatingsystem.demos.entry.dto.oder.OrderPayRequest;
import com.eatingsystem.demos.entry.dto.oder.OrderUserIdRequest;
import com.eatingsystem.demos.entry.dto.oder.orderAddRequest;
import com.eatingsystem.demos.entry.dto.oder.orderCheckDto;
import com.eatingsystem.demos.entry.orders;
import com.eatingsystem.demos.exception.BusinessException;
import com.eatingsystem.demos.exception.ThrowUtil;
import com.eatingsystem.demos.service.DishService;
import com.eatingsystem.demos.service.OrderService;
import com.eatingsystem.demos.service.TableService;
import org.springframework.beans.BeanUtils;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.PostConstruct;
import javax.annotation.Resource;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/order")
public class OrderController {

    /**
     * 本日收益
     */
    private volatile double todaySum = 0.0;

    /**
     * 周收益
     */
    private double weekSum  = 0.0;

    /**
     * 总收益
     */
    private double totalSum = 0.0;

    @Resource
    private OrderService orderService;

    @Resource
    private TableService tableService;

    @Resource
    private StringRedisTemplate stringRedisTemplate;

    /**
     * 根据用户查询订单(简易)
     * @param userID
     * @return
     */
    @PostMapping("/select/sample")
    public BaseResponse<List<orderVO>> select(Long userID){
        ThrowUtil.throwIf(userID == null,new BusinessException(ErrorCode.PARAMS_ERROR,"传入参数为空"));
        QueryWrapper<orders> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("UserId", userID);
        List<orders> ordersList = orderService.list(queryWrapper);
        List<orderVO> orderVOList = ordersList.stream().map(order -> {
            return orderVO.getOrderVO(order);
        }).collect(Collectors.toList());
        return ResultUtil.success(orderVOList);
    }

    /**
     * 删除订单
     * @param orderID
     * @return
     */
    @PostMapping("/delete")
    public BaseResponse<String> delete(Long orderID ){
        ThrowUtil.throwIf(orderID == null,new BusinessException(ErrorCode.PARAMS_ERROR,"传入参数为空"));
        boolean b = orderService.removeById(orderID);
        if(!b){
            ThrowUtil.throwIf(true,new BusinessException(ErrorCode.OPERATION_ERROR,"删除失败"));
        }
        return ResultUtil.success("删除成功");
    }

    @PostMapping("select/id")
    public BaseResponse<orders> selectById( Long orderID ){
        ThrowUtil.throwIf(orderID == null,new BusinessException(ErrorCode.PARAMS_ERROR,"传入参数为空"));
        orders orders = orderService.getById(orderID);
        return ResultUtil.success(orders);
    }

    @PostMapping("add")
    public BaseResponse<orderCheckDto> add(@RequestBody orderAddRequest orderRequest){
        ThrowUtil.throwIf(orderRequest == null,new BusinessException(ErrorCode.PARAMS_ERROR,"传入参数为空"));
        if(orderRequest.getUserid() == null || orderRequest.getTableid() == null){
            ThrowUtil.throwIf(true,new BusinessException(ErrorCode.PARAMS_ERROR,"传入参数错误,请重新生成订单"));
        }
        // 更新排行榜
        List<String> disheslist = orderRequest.getDisheslist();
        disheslist.stream().forEach(dish ->{
            stringRedisTemplate.opsForZSet().incrementScore("dishCount",dish,1);
        });
        String string = StrUtil.toString(disheslist);
        orderRequest.setOrdertime(LocalDateTime.now());
        orders orders = new orders();
        BeanUtils.copyProperties(orderRequest, orders);
        orders.setDisheslist(string);
        boolean save = orderService.save(orders);
        if (!save){
            ThrowUtil.throwIf(true,new BusinessException(ErrorCode.OPERATION_ERROR,"订单生成失败"));
        }
        // 更新座位表

        //返回数据
        orderCheckDto orderCheckDto = new orderCheckDto();
        BeanUtils.copyProperties(orders,orderCheckDto);
        return ResultUtil.success(orderCheckDto);
    }

    @PostMapping("select/count")
    public BaseResponse<Long> selectCount(){
        try {
            QueryWrapper<orders> queryWrapper = new QueryWrapper<>();
            LocalDate today = LocalDate.now();
            long totalOrders = orderService.count();
            System.out.println("数据库总订单数: " + totalOrders);
            queryWrapper.apply("DATE(ordertime) = {0}", today);
            long count = orderService.count(queryWrapper);
            System.out.println("今日订单数量: " + count + ", 日期: " + today);
            if (count == 0) {
                List<orders> allOrders = orderService.list();
                System.out.println("所有订单的日期分布:");
                allOrders.forEach(order -> {
                    if (order.getOrdertime() != null) {
                        System.out.println("订单ID: " + order.getOrderid() + ", 时间: " + order.getOrdertime());
                    }
                });
            }

            return ResultUtil.success(count);
        } catch (Exception e) {
            System.err.println("统计今日订单数量失败: " + e.getMessage());
            e.printStackTrace();
            return ResultUtil.error(ErrorCode.SYSTEM_ERROR, "统计今日订单数量失败: " + e.getMessage());
        }
    }

    @PostMapping("/order/userId")
    public BaseResponse<List<orderVO>> selectByUserId(@RequestBody OrderUserIdRequest orderUserIdRequest){
        ThrowUtil.throwIf(orderUserIdRequest == null,new BusinessException(ErrorCode.PARAMS_ERROR,"传入参数为空"));
        QueryWrapper<orders> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("userid", orderUserIdRequest.getUserid());
        List<orders> ordersList = orderService.list(queryWrapper);
        List<orderVO> orderVOList = ordersList.stream().map(orders -> {
            return orderVO.getOrderVO(orders);
        }).collect(Collectors.toList());
        return ResultUtil.success(orderVOList);
    }

    @PostMapping("/pay")
    public BaseResponse<Boolean> pay(@RequestBody OrderPayRequest orderPayRequest){
        if(orderPayRequest.getStatus() == 1){
            QueryWrapper<orders> queryWrapper = new QueryWrapper<>();
            queryWrapper.eq("OrderId",orderPayRequest.getOrderID());
            orders orders = orderService.getOne(queryWrapper);
            if(orders == null){
                ThrowUtil.throwIf(true,new BusinessException(ErrorCode.PARAMS_ERROR,"订单不存在"));
            }
            orders.setPaymentstatus(1);
            boolean b = orderService.updateById(orders);
            if(!b){
                ThrowUtil.throwIf(true,new BusinessException(ErrorCode.OPERATION_ERROR,"支付失败"));
            }
            todaySum += orders.getPaymoney().doubleValue();
            weekSum += orders.getPaymoney().doubleValue();
            totalSum += orders.getPaymoney().doubleValue();

            orderService.DishCount(orders);

            return ResultUtil.success(true);
        }
        ThrowUtil.throwIf(true,ErrorCode.OPERATION_ERROR,"支付失败");
        return ResultUtil.success(false);
    }

    @PostMapping("/getSums")
    public BaseResponse<BusinessVO> getSum(){
        BusinessVO businessVO = new BusinessVO();
        businessVO.setBusinessData(LocalDate.now().toString());
        businessVO.setRestaurantTodayAmount(todaySum);
        businessVO.setRestaurantWeekAmount(weekSum);
        businessVO.setTotalAmount(totalSum);
        return ResultUtil.success(businessVO);
    }

    @PostMapping("/sum/today")
    public BaseResponse<Double> getTodaySum(){
        return ResultUtil.success(todaySum);
    }

    @PostMapping("/sum/week")
    public BaseResponse<Double> getWeekSum(){
         return ResultUtil.success(weekSum);
    }

    @PostMapping("/sum/total")
    public BaseResponse<Double> getTotalSum(){
        return ResultUtil.success(totalSum);
    }
//
//    /**
//     * 测试数据库
//     */
//    @PostMapping("/test/db")
//    public BaseResponse<String> testDatabase(){
//        try {
//            long totalCount = orderService.count();
//            List<orders> allOrders = orderService.list();
//
//            StringBuilder result = new StringBuilder();
//            result.append("数据库连接正常\n");
//            result.append("总订单数: ").append(totalCount).append("\n");
//            result.append("订单详情:\n");
//
//            for (orders order : allOrders) {
//                result.append("订单ID: ").append(order.getOrderid())
//                      .append(", 时间: ").append(order.getOrdertime())
//                      .append(", 支付状态: ").append(order.getPaymentstatus())
//                      .append(", 金额: ").append(order.getPaymoney())
//                      .append("\n");
//            }
//
//            return ResultUtil.success(result.toString());
//        } catch (Exception e) {
//            return ResultUtil.error(ErrorCode.SYSTEM_ERROR, "数据库测试失败: " + e.getMessage());
//        }
//    }
//
//    /**
//     * 测试日期
//     */
//    @PostMapping("/test/date")
//    public BaseResponse<String> testDateFilter(){
//        try {
//            LocalDate today = LocalDate.now();
//            LocalDate yesterday = today.minusDays(1);
//
//            StringBuilder result = new StringBuilder();
//            result.append("今日日期: ").append(today).append("\n");
//            result.append("昨日日期: ").append(yesterday).append("\n\n");
//
//            // 测试今日订单
//            QueryWrapper<orders> todayQuery = new QueryWrapper<>();
//            todayQuery.apply("DATE(ordertime) = {0}", today);
//            long todayCount = orderService.count(todayQuery);
//            result.append("今日订单数: ").append(todayCount).append("\n");
//
//            // 测试昨日订单
//            QueryWrapper<orders> yesterdayQuery = new QueryWrapper<>();
//            yesterdayQuery.apply("DATE(ordertime) = {0}", yesterday);
//            long yesterdayCount = orderService.count(yesterdayQuery);
//            result.append("昨日订单数: ").append(yesterdayCount).append("\n");
//
//            // 测试本周订单
//            QueryWrapper<orders> weekQuery = new QueryWrapper<>();
//            weekQuery.apply("ordertime >= {0}", today.minusDays(7));
//            long weekCount = orderService.count(weekQuery);
//            result.append("本周订单数: ").append(weekCount).append("\n");
//
//            return ResultUtil.success(result.toString());
//        } catch (Exception e) {
//            return ResultUtil.error(ErrorCode.SYSTEM_ERROR, "日期过滤测试失败: " + e.getMessage());
//        }
//    }

    /**
     * 获取最近10条订单
     * @return
     */
    @PostMapping("/order/last")
    public BaseResponse<List<orders>> getLastOrder(){
        QueryWrapper<orders> queryWrapper = new QueryWrapper<>();
        queryWrapper.orderByDesc("ordertime").last("LIMIT 10");
        List<orders> randomDishes = orderService.list(queryWrapper);
        return ResultUtil.success(randomDishes);
    }
    
    @PostConstruct
    public void init() {
        //1.查询已支付订单
        QueryWrapper<orders> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("paymentstatus", 1);
        List<orders> paidOrders = orderService.list(queryWrapper);
        
        //2.计算收益
        LocalDate today = LocalDate.now();
        for (orders order : paidOrders) {
            double amount = order.getPaymoney().doubleValue();
            if(StrUtil.isEmpty(order.getOrdertime().toString())) {
                continue;
            }
            LocalDate orderDate = order.getOrdertime().toLocalDate();
            
            totalSum += amount;
            
            if (orderDate.equals(today)) {
                todaySum += amount;
            }
            
            if (orderDate.isAfter(today.minusDays(7))) {
                weekSum += amount;
            }
        }
    }
}
