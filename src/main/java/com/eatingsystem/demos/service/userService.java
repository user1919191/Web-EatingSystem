package com.eatingsystem.demos.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.eatingsystem.demos.entry.Users;
import com.eatingsystem.demos.entry.VO.loginUserVO;

import javax.servlet.http.HttpServletRequest;

public interface userService extends IService<Users> {

    loginUserVO login(String userAccount, String userPassword, HttpServletRequest httpServletRequest);

    loginUserVO getLoginUserVO(Users users);

    Users getLoginUser(HttpServletRequest httpServletRequest);

    loginUserVO register(String userAccount,String userPassword);
}
