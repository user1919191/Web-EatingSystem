package com.eatingsystem.demos.entry.VO;

import lombok.Data;

import java.io.Serializable;
import java.util.Date;
/**
 * @author 我要大声哈哈哈哈(user1919191)
 * @Profieession https://github.com/user1919191
 */

/**
 * 已登陆用户(脱敏)
 */

@Data
public class loginUserVO implements Serializable {
    private Long Userid;

    private String Username;

    private String Useraccount;

    private String Usersex;

    private int Userage;

    private String Userrole;

    private static final long serialVersionUID = 1L;


}
