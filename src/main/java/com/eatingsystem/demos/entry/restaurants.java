package com.eatingsystem.demos.entry;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import lombok.Data;

@Data
public class restaurants {
    @TableId(type = IdType.INPUT)
    private String Restaurantname;

    private String Restaurantpicture;

    private String Restaurantcomment;

    private int Restaurantstatus;

    // 营业状态常量
    public static final int StatusClosed = 0;  // 未营业
    public static final int StatusOpen = 1;    // 正在营业
}
