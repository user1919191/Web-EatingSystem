package com.eatingsystem.demos.controller;


import cn.hutool.core.util.StrUtil;
import com.eatingsystem.demos.common.BaseResponse;
import com.eatingsystem.demos.common.ErrorCode;
import com.eatingsystem.demos.common.ResultUtil;
import com.eatingsystem.demos.entry.dining;
import com.eatingsystem.demos.entry.dto.table.TableAddRequest;
import com.eatingsystem.demos.entry.dto.table.TableFindRequest;
import com.eatingsystem.demos.exception.BusinessException;
import com.eatingsystem.demos.exception.ThrowUtil;
import com.eatingsystem.demos.service.TableService;
import org.springframework.beans.BeanUtils;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.PostConstruct;
import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/table")
public class TableController {



    @Resource
    private TableService tableService;

    @Resource
    private StringRedisTemplate stringRedisTemplate;

    @PostMapping("/add")
    public BaseResponse<Boolean> addTable(@RequestBody TableAddRequest tableAddRequest, HttpServletRequest httpServletRequest){
        ThrowUtil.throwIf(tableAddRequest == null ||httpServletRequest == null , ErrorCode.PARAMS_ERROR,"传入参数为空");
        ThrowUtil.throwIf(tableAddRequest.getTableid().length() > 10, ErrorCode.PARAMS_ERROR, "餐桌号过长");
        ThrowUtil.throwIf(tableAddRequest.getTablecapacity() == 0, ErrorCode.PARAMS_ERROR, "座位数不能为0");
        ThrowUtil.throwIf(
                !StrUtil.toString(tableAddRequest.getTablecapacity()).matches("^\\d+$") || tableAddRequest.getTablecapacity() > 10,
                ErrorCode.PARAMS_ERROR,
                "餐桌号必须为不超过10位的纯数字"
        );

        dining dining = new dining();
        BeanUtils.copyProperties(tableAddRequest, dining);

        boolean save = tableService.save(dining);
        if(!save){
            throw new BusinessException(ErrorCode.SYSTEM_ERROR,"添加餐桌失败");
        }
        return ResultUtil.success(save);
    }

    @PostMapping("/delete")
    public BaseResponse<Boolean> deleteTable(@RequestBody TableFindRequest tableFindRequest, HttpServletRequest httpServletRequest){
        ThrowUtil.throwIf(tableFindRequest == null ||httpServletRequest == null , ErrorCode.PARAMS_ERROR,"传入待删除的餐桌号为空");

        boolean isDelete = tableService.removeById(tableFindRequest.getTableid());
        if(!isDelete){
            throw new BusinessException(ErrorCode.SYSTEM_ERROR,"删除餐桌失败");
        }
        return ResultUtil.success(isDelete);
    }

    @PostMapping("/update")
    public BaseResponse<Boolean> updateTable(@RequestBody TableAddRequest tableAddRequest, HttpServletRequest httpServletRequest){
        ThrowUtil.throwIf(tableAddRequest == null ||httpServletRequest == null , ErrorCode.PARAMS_ERROR,"传入参数为空");
        ThrowUtil.throwIf(tableAddRequest.getTableid().length() > 10, ErrorCode.PARAMS_ERROR, "餐桌号过长");
        ThrowUtil.throwIf(tableAddRequest.getTablecapacity() == 0, ErrorCode.PARAMS_ERROR, "座位数不能为0");
        ThrowUtil.throwIf(
                !StrUtil.toString(tableAddRequest.getTablecapacity()).matches("^\\d+$") || tableAddRequest.getTablecapacity() > 10,
                ErrorCode.PARAMS_ERROR,
                "餐桌号必须为不超过10位的纯数字"
        );

        dining dining = new dining();
        BeanUtils.copyProperties(tableAddRequest, dining);
        boolean isUpdate = tableService.updateById(dining);
        if(!isUpdate){
            throw new BusinessException(ErrorCode.SYSTEM_ERROR,"更新餐桌失败");
        }
        return ResultUtil.success(isUpdate);
    }

    @PostMapping("/get")
    public BaseResponse<Integer> getTable(TableFindRequest tableFindRequest, HttpServletRequest httpServletRequest){
        int i = tableService.updateTableStatus(tableFindRequest.getTableid());
        return ResultUtil.success(i);
    }

    @PostMapping("/list")
    public BaseResponse<List<dining>> listTable(HttpServletRequest httpServletRequest){
        return ResultUtil.success(tableService.list());
    }
}
