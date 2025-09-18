package com.eatingsystem.demos.service.imp;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.eatingsystem.demos.entry.Dishcategorys;
import com.eatingsystem.demos.mapper.CategoryMapper;
import com.eatingsystem.demos.service.CategoryService;
import org.springframework.stereotype.Service;

@Service
public class CategoryServiceImp extends ServiceImpl<CategoryMapper, Dishcategorys> implements CategoryService {
}
