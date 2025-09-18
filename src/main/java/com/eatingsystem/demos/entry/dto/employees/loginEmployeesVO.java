package com.eatingsystem.demos.entry.dto.employees;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import lombok.Data;

import java.io.Serializable;

@Data
public class loginEmployeesVO implements Serializable {
    private Long Employeeid;
    private String Employeesname;
    private String Usersex;
    private int Employeesage;
    private String Employeesrole;
    private String Employeestatus;
}
