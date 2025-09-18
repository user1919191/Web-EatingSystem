package com.eatingsystem.demos.entry.VO;

import com.eatingsystem.demos.entry.orders;
import lombok.Data;
import org.apache.poi.hpsf.Decimal;
import org.springframework.beans.BeanUtils;

@Data
public class orderVO {
    private String orderStatus;
    private Decimal payMoney;
    private String orderTime;
    private String Ordercomment;

    public static orderVO getOrderVO(orders orders){
        if(orders == null){
            return null;
        }
        orderVO orderVO = new orderVO();
        BeanUtils.copyProperties(orders,orderVO);
        return orderVO;
    }

    public static orders getOrder(orderVO orderVO){
        if(orderVO == null){
            return null;
        }
        orders orders = new orders();
        BeanUtils.copyProperties(orderVO, orders);
        return orders;
    }
}
