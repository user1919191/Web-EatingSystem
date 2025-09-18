package com.eatingsystem.demos.entry.dto.user;

import lombok.Data;

import java.io.Serializable;
/**
 * @author 我要大声哈哈哈哈(user1919191)
 * @Profieession https://github.com/user1919191
 */

/**
 * 用户编辑资料请求
 */
@Data
public class UserEditRequest implements Serializable {

    private Long userid;
    private String username;
    private String useraccount;
    private String userpassword;
    private String usersex;
    private int userage;
    private String userrole;
}