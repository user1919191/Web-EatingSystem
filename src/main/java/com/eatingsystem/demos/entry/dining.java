package com.eatingsystem.demos.entry;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import lombok.Data;

@Data
public class dining {
    @TableId(type = IdType.ASSIGN_ID)
    private String tableid;

    private int tablestatus;
    private int tablecapacity;
}
