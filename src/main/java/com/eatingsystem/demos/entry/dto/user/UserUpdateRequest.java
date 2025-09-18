package com.eatingsystem.demos.entry.dto.user;

import lombok.Data;

import java.io.Serializable;
/**
 * @author 我要大声哈哈哈哈(user1919191)
 * @Profieession https://github.com/user1919191
 */

/**
 * 用户更新请求
 */
@Data
public class UserUpdateRequest implements Serializable {

    private Long Userid;

    private String Username;

    private String Useraccount;

    private String Userpassword;

    private String Usersex;

    private int Userage;

    private String Userrole;

    private static final long serialVersionUID = 1L;
}