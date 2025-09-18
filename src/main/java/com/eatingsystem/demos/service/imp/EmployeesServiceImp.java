package com.eatingsystem.demos.service.imp;


import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.eatingsystem.demos.entry.Employees;
import com.eatingsystem.demos.mapper.EmployeesMapper;
import com.eatingsystem.demos.service.employeesService;
import org.springframework.stereotype.Service;

@Service
public class EmployeesServiceImp extends ServiceImpl<EmployeesMapper, Employees> implements employeesService {

}
