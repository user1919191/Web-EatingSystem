package com.eatingsystem.demos.entry;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import lombok.Data;

import java.io.Serializable;

@Data
public class Users implements Serializable {

    @TableId(type = IdType.ASSIGN_ID)
    private Long Userid;

    private String Username;

    private String Useraccount;

    private String Userpassword;

    private String Usersex;

    private int Userage;

    private String Userrole;

}
