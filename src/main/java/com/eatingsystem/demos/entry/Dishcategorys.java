package com.eatingsystem.demos.entry;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import lombok.Data;

@Data
public class Dishcategorys {
    @TableId(type = IdType.ASSIGN_ID)
    private String categoryid;

    private String categoryname;
}
