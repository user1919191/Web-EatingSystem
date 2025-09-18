package com.eatingsystem.demos.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.eatingsystem.demos.Contanst.UserConstant;
import com.eatingsystem.demos.common.BaseResponse;
import com.eatingsystem.demos.common.DeleteRequest;
import com.eatingsystem.demos.common.ErrorCode;
import com.eatingsystem.demos.common.ResultUtil;
import com.eatingsystem.demos.entry.Employees;
import com.eatingsystem.demos.entry.dto.employees.EmployeesEditrequest;
import com.eatingsystem.demos.entry.dto.employees.EmployeesUpdateRequest;
import com.eatingsystem.demos.entry.dto.employees.Employeesaddrequest;
import com.eatingsystem.demos.entry.dto.employees.loginEmployeesVO;
import com.eatingsystem.demos.entry.orders;
import com.eatingsystem.demos.exception.BusinessException;
import com.eatingsystem.demos.exception.ThrowUtil;
import com.eatingsystem.demos.service.OrderService;
import com.eatingsystem.demos.service.employeesService;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/employees")
@Slf4j
public class employeesController {
    @Resource
    private employeesService employeesservice;


    @PostMapping("/add")
    public BaseResponse<Long> addEmployees(@RequestBody Employeesaddrequest employeesAddRequest)
    {
        //1.参数校验
        ThrowUtil.throwIf(employeesAddRequest == null  , ErrorCode.PARAMS_ERROR,"传入参数为空");

        //3.新增员工
        Employees employees = new Employees();
        BeanUtils.copyProperties(employeesAddRequest, employees);
        boolean save = employeesservice.save(employees);
        ThrowUtil.throwIf(!save,new BusinessException(ErrorCode.SYSTEM_ERROR,"添加员工失败"));
        return ResultUtil.success(employees.getEmployeeid());
    }

    //管理员删除员工
    @PostMapping("/delete")
    public BaseResponse<Boolean> deleteEmployees(@RequestBody DeleteRequest employeesDeleteRequest, HttpServletRequest httpServletRequest){
        //1.参数校验
        ThrowUtil.throwIf(employeesDeleteRequest == null ||httpServletRequest == null ,ErrorCode.PARAMS_ERROR,"传入参数为空");
        ThrowUtil.throwIf(employeesDeleteRequest.getId() <= 0 ,new BusinessException(ErrorCode.PARAMS_ERROR,"传入员工ID不合法"));

        //2.删除员工
        boolean IsDelete = employeesservice.removeById(employeesDeleteRequest.getId());
        ThrowUtil.throwIf(!IsDelete,new BusinessException(ErrorCode.SYSTEM_ERROR,"删除员工失败"));
        return ResultUtil.success(IsDelete);
    }


    //管理员更新员工
    @PostMapping("/update")
    public BaseResponse<Boolean> updateEmployees(@RequestBody EmployeesUpdateRequest employeesUpdateRequest, HttpServletRequest httpServletRequest){
        //1.参数校验
        ThrowUtil.throwIf(employeesUpdateRequest == null || httpServletRequest == null,new BusinessException(ErrorCode.PARAMS_ERROR,"传入参数为空"));
        ThrowUtil.throwIf(employeesUpdateRequest.getEmployeeid() <= 0 ,new BusinessException(ErrorCode.PARAMS_ERROR,"传入员工ID不合法"));

        //2.检查员工是否存在
        Employees employee= employeesservice.getById(employeesUpdateRequest.getEmployeeid());
        ThrowUtil.throwIf(employee == null,new BusinessException(ErrorCode.NOT_FOUND,"员工不存在"));

        //3.更新员工信息
        BeanUtils.copyProperties(employeesUpdateRequest, employee);
        boolean update =employeesservice.updateById(employee);
        ThrowUtil.throwIf(!update,new BusinessException(ErrorCode.SYSTEM_ERROR,"更新员工失败"));

        //4.获取员工并且更新
        return ResultUtil.success(update);
    }


    //管理员编辑员工
    @PostMapping("/edit")
    public BaseResponse<Boolean> EditUser(@RequestBody EmployeesEditrequest employeesEditRequest, HttpServletRequest httpServletRequest) {
        //1.参数校验
        ThrowUtil.throwIf(employeesEditRequest == null || httpServletRequest == null,new BusinessException(ErrorCode.PARAMS_ERROR,"传入参数为空"));

        //3.检验禁止编辑部分
        if(employeesEditRequest.getEmployname().length() >= 10) {
            ThrowUtil.throwIf(true,new BusinessException(ErrorCode.PARAMS_ERROR,"员工名长度不能超过10"));
        }
        if(employeesEditRequest.getEmployeerole().length() >= 20) {
            ThrowUtil.throwIf(true,new BusinessException(ErrorCode.PARAMS_ERROR,"账号长度不能超过20"));
        }
        //4.执行更新部分
        Employees employees = new Employees();
        BeanUtils.copyProperties(employeesEditRequest, employees);
        boolean updatedById = employeesservice.updateById(employees);
        ThrowUtil.throwIf(!updatedById,ErrorCode.OPERATION_ERROR,"更新用户信息失败");
        return ResultUtil.success(updatedById);
    }

    //获取员工列表
    @PostMapping("/list")
    public BaseResponse<List<Employees>> listUserByPage(){
        //2.获取员工信息
        List<Employees> list = employeesservice.list();
        //3.放回员工信息
        return ResultUtil.success(list);
    }

}