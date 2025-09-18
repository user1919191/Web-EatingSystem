package com.eatingsystem.demos.entry.dto.employees;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import lombok.Data;

import java.io.Serializable;

@Data
public class EmployeesEditrequest implements Serializable {
    private Long employeeid;
    private String employname;
    private String employeesex;
    private int employeeage;
    private String employeerole;
    private String employeestatus;
}
