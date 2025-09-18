package com.eatingsystem.demos.service.imp;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.eatingsystem.demos.common.ErrorCode;
import com.eatingsystem.demos.entry.Users;
import com.eatingsystem.demos.entry.VO.loginUserVO;
import com.eatingsystem.demos.exception.BusinessException;
import com.eatingsystem.demos.exception.ThrowUtil;
import com.eatingsystem.demos.mapper.UserMapper;
import com.eatingsystem.demos.service.userService;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import javax.servlet.http.HttpServletRequest;

import static com.eatingsystem.demos.Contanst.UserConstant.User_Status_Login;

@Service
public class userServiceImp extends ServiceImpl<UserMapper, Users> implements userService {

    /**
     * 用户登录
     * @param userAccount
     * @param userPassword
     * @param httpServletRequest
     * @return
     */
    @Override
    public loginUserVO login(String userAccount, String userPassword, HttpServletRequest httpServletRequest) {
        //1.参数校验
        ThrowUtil.throwIf(StringUtils.isAnyBlank(userAccount,userPassword),ErrorCode.PARAMS_ERROR,"请输入账号或者密码");

        //2.查询用户是否存在
        QueryWrapper<Users> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("userAccount",userAccount);
        Users users = this.baseMapper.selectOne(queryWrapper);
        if(users == null) {
            throw new BusinessException(ErrorCode.OPERATION_ERROR,"用户不存在");
        }
        boolean checked= StringUtils.equals(users.getUserpassword(),userPassword);
        //2.1密码校验
        if(!checked) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR,"密码错误");
        }
        return this.getLoginUserVO(users);
    }

    /**
     * User脱敏
     * @param users
     * @return
     */
    @Override
    public loginUserVO getLoginUserVO(Users users) {
        //1.参数校验
        ThrowUtil.throwIf(users == null,ErrorCode.PARAMS_ERROR,"用户不存在");
        //2.数据脱敏
        loginUserVO loginUserVO = new loginUserVO();
        BeanUtils.copyProperties(users,loginUserVO);
        //3.结果校验
        if(loginUserVO == null)
        {
            ThrowUtil.throwIf(true,ErrorCode.OPERATION_ERROR,"获取登录用户失败");
        }
        return loginUserVO;
    }

    /**
     * 获取当前登录用户
     * @param httpServletRequest
     * @return
     */
    @Override
    public Users getLoginUser(HttpServletRequest httpServletRequest) {
        //2.获取用户信息
        Users users = this.getLoginUser(httpServletRequest);
        ThrowUtil.throwIf(users == null, ErrorCode.NOT_LOGIN,"用户不存在");

        return users;
    }

    @Override
    public loginUserVO register(String userAccount, String userPassword) {
        //1.参数校验
        ThrowUtil.throwIf(StringUtils.isAnyBlank(userAccount,userPassword),ErrorCode.PARAMS_ERROR,"请输入账号或者密码");

        //2.查询用户是否存在
        QueryWrapper<Users> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("userAccount",userAccount);
        long count = this.baseMapper.selectCount(queryWrapper);
        if(count > 0 )
        {
            throw new BusinessException(ErrorCode.OPERATION_ERROR,"用户账号已存在");
        }
        Users users = new Users();
        users.setUseraccount(userAccount);
        users.setUserpassword(userPassword);
        users.setUsername("用户"+userAccount.substring(userAccount.length()-6));
        users.setUserage(18);
        users.setUsersex("未填写");
        users.setUserrole("用户");
        boolean save = this.save(users);
        if(!save) {
            throw new BusinessException(ErrorCode.OPERATION_ERROR,"注册失败");
        }
        return this.getLoginUserVO(users);
    }
}
