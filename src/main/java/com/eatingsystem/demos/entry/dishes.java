package com.eatingsystem.demos.entry;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import lombok.Data;

@Data
public class dishes {
    @TableId(type = IdType.ASSIGN_ID)
    private String dishid;
    private String dishname;
    private double dishprice;
    private String dishpicture;
    private String dishcomment;
    private String categoryid;
    private int dishstatus;
}
