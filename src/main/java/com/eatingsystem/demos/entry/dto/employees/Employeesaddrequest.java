package com.eatingsystem.demos.entry.dto.employees;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import lombok.Data;

import java.io.Serializable;
@Data
public class Employeesaddrequest implements Serializable {
    private int employeeage;
    private String employeerole;
    private String employeesex;
    private int employeestatus;
    private String employname;
}
