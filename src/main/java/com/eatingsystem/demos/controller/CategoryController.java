package com.eatingsystem.demos.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.eatingsystem.demos.common.BaseResponse;
import com.eatingsystem.demos.common.ErrorCode;
import com.eatingsystem.demos.common.ResultUtil;
import com.eatingsystem.demos.entry.Dishcategorys;
import com.eatingsystem.demos.entry.dto.category.CategoryAddRequest;
import com.eatingsystem.demos.entry.dto.category.CategoryFindRequest;
import com.eatingsystem.demos.exception.BusinessException;
import com.eatingsystem.demos.exception.ThrowUtil;
import com.eatingsystem.demos.service.CategoryService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.util.List;

@RestController
@Slf4j
@RequestMapping("/category")
public class CategoryController {
    @Resource
    private CategoryService categoryService;


    @PostMapping("/add")
    public BaseResponse<Boolean> addCategory(@RequestBody CategoryAddRequest categoryAddRequest , HttpServletRequest httpServletRequest){
        ThrowUtil.throwIf(categoryAddRequest == null ||httpServletRequest == null , ErrorCode.PARAMS_ERROR,"传入参数为空");
        ThrowUtil.throwIf(categoryAddRequest.getCategoryid().length() > 10, ErrorCode.PARAMS_ERROR,"分类ID过长");
        ThrowUtil.throwIf(categoryAddRequest.getCategoryname().length() > 30, ErrorCode.PARAMS_ERROR,"分类名称过长");

        String categoryname = categoryAddRequest.getCategoryname();
        QueryWrapper<Dishcategorys> queryWrapper= new QueryWrapper<>();
        queryWrapper.eq("CategoryName",categoryname);
        long count = categoryService.count(queryWrapper);
        if(count > 0){
            throw new BusinessException(ErrorCode.OPERATION_ERROR,"分类已存在");
        }

        Dishcategorys dishcategorys = new Dishcategorys();
        BeanUtils.copyProperties(categoryAddRequest,dishcategorys);
//        log.warn("id：{}，name:{}",dishcategorys.getCategoryid(),dishcategorys.getCategoryname());
        boolean save = categoryService.save(dishcategorys);
        if(!save){
            throw new BusinessException(ErrorCode.SYSTEM_ERROR,"添加分类失败");
        }
        return ResultUtil.success(save);
    }

    @PostMapping("/delete")
    public BaseResponse<Boolean> deleteCategory(@RequestBody CategoryFindRequest categoryFindRequest , HttpServletRequest httpServletRequest){
        ThrowUtil.throwIf(categoryFindRequest == null ||httpServletRequest == null , ErrorCode.PARAMS_ERROR,"传入参数为空");
        ThrowUtil.throwIf(categoryFindRequest.getCategoryid().length() > 10, ErrorCode.PARAMS_ERROR,"分类ID过长");

        boolean isDelete = categoryService.removeById(categoryFindRequest.getCategoryid());
        if(!isDelete){
            throw new BusinessException(ErrorCode.SYSTEM_ERROR,"删除分类失败");
        }
        return ResultUtil.success(isDelete);
    }

    @PostMapping("/update")
    public BaseResponse<Boolean> updateCategory(@RequestBody CategoryAddRequest categoryAddRequest , HttpServletRequest httpServletRequest){
        ThrowUtil.throwIf(categoryAddRequest == null ||httpServletRequest == null , ErrorCode.PARAMS_ERROR,"传入参数为空");
        ThrowUtil.throwIf(categoryAddRequest.getCategoryid().length() > 10, ErrorCode.PARAMS_ERROR,"分类ID过长");

        Dishcategorys dishcategorys = new Dishcategorys();
        BeanUtils.copyProperties(categoryAddRequest,dishcategorys);
        boolean isUpdate = categoryService.updateById(dishcategorys);
        if(!isUpdate){
            throw new BusinessException(ErrorCode.SYSTEM_ERROR,"更新分类失败");
        }
        return ResultUtil.success(isUpdate);
    }

    @PostMapping("/get")
    public BaseResponse<Dishcategorys> getCategory(@RequestBody CategoryFindRequest categoryFindRequest , HttpServletRequest httpServletRequest){
        ThrowUtil.throwIf(categoryFindRequest == null ||httpServletRequest == null , ErrorCode.PARAMS_ERROR,"传入参数为空");
        ThrowUtil.throwIf(categoryFindRequest.getCategoryid().length() > 10, ErrorCode.PARAMS_ERROR,"分类ID过长");

        Dishcategorys dishcategorys = categoryService.getById(categoryFindRequest.getCategoryid());
        if(dishcategorys == null){
            throw new BusinessException(ErrorCode.NOT_FOUND,"未找到该分类");
        }
        return ResultUtil.success(dishcategorys);
    }

    @PostMapping("/list")
    public BaseResponse<List<Dishcategorys>> listCategory(){
        List<Dishcategorys> list = categoryService.list();
        return ResultUtil.success(list);
    }
}
