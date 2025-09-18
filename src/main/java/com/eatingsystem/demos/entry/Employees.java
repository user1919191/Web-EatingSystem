package com.eatingsystem.demos.entry;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import lombok.Data;

import java.io.Serializable;

@Data
public class Employees implements Serializable {
    @TableId(type = IdType.ASSIGN_ID)
    private Long Employeeid;
    private String Employname;
    private String Employeesex;
    private int Employeeage;
    private String Employeerole;
    private String Employeestatus;

}
