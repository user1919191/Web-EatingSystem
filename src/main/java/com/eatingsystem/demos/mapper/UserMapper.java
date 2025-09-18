package com.eatingsystem.demos.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.eatingsystem.demos.entry.Users;
import com.eatingsystem.demos.entry.VO.loginUserVO;

import javax.servlet.http.HttpServletRequest;


public interface UserMapper extends BaseMapper<Users> {
    loginUserVO login(String userAccount, String userPassword, HttpServletRequest httpServletRequest);
}
