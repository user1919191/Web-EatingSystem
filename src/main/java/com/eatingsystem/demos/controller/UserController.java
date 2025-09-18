package com.eatingsystem.demos.controller;


import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.eatingsystem.demos.Contanst.UserConstant;
import com.eatingsystem.demos.common.BaseResponse;
import com.eatingsystem.demos.common.DeleteRequest;
import com.eatingsystem.demos.common.ErrorCode;
import com.eatingsystem.demos.common.ResultUtil;
import com.eatingsystem.demos.entry.dto.user.*;
import com.eatingsystem.demos.entry.Users;
import com.eatingsystem.demos.entry.VO.loginUserVO;
import com.eatingsystem.demos.entry.orders;
import com.eatingsystem.demos.exception.BusinessException;
import com.eatingsystem.demos.exception.ThrowUtil;
import com.eatingsystem.demos.service.OrderService;
import com.eatingsystem.demos.service.userService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/user")
@Slf4j
public class UserController {

    @Resource
    private userService Userservice;

    @Resource
    private OrderService orderService;

    @PostMapping("/login")
    public BaseResponse<loginUserVO> login(@RequestBody LoginRequest loginRequest, HttpServletRequest request) {
        //1.参数校验
        ThrowUtil.throwIf(loginRequest == null, ErrorCode.PARAMS_ERROR,"用户名或密码不能为空");
        //2.格式校验
        String userAccount = loginRequest.getUserAccount();
        String userPassword = loginRequest.getPassword();
        if(userAccount.length() < 4 || userAccount.length() > 20) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR,"用户账号格式错误");
        }
        //2.校验密码格式
        if(userPassword.length() < 8 || userPassword.length() > 20) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR,"用户密码格式错误");
        }
        //3.查询数据库
        loginUserVO login = Userservice.login(userAccount, userPassword, request);
        if (login != null) {
            return ResultUtil.success(login);
        } else {
            return ResultUtil.error(ErrorCode.PARAMS_ERROR, "登录失败");
        }
    }

    /**
     * 获取当前登录用户信息(脱敏)
     * @return
     */
    @GetMapping("/get/login")
    public BaseResponse<loginUserVO> getLoginUserVO(Long id) {
        ThrowUtil.throwIf(id == null, ErrorCode.PARAMS_ERROR,"用户不存在");
        Users loginUsers = Userservice.getById(id);
        return ResultUtil.success(Userservice.getLoginUserVO(loginUsers));
    }

    @PostMapping("/regist")
    public BaseResponse<loginUserVO> register(@RequestBody UserRegisterRequest userRegisterRequest){
        ThrowUtil.throwIf(userRegisterRequest == null,new BusinessException(ErrorCode.PARAMS_ERROR,"传入参数为空"));
        if(!userRegisterRequest.getUserPassword().equals(userRegisterRequest.getCheckedPassword())){
            throw new BusinessException(ErrorCode.PARAMS_ERROR,"两次密码不一致");
        }
        String userAccount = userRegisterRequest.getUserAccount();
        String userPassword = userRegisterRequest.getUserPassword();
        loginUserVO vo = Userservice.register(userAccount,userPassword);
        if (vo != null) {
            // 默认用户权限为"用户"
            if (vo.getUserrole() == null || vo.getUserrole().isEmpty()) {
                vo.setUserrole("用户");
            }
            return ResultUtil.success(vo);
        } else {
            return ResultUtil.error(ErrorCode.PARAMS_ERROR, "注册失败");
        }
    }

    @PostMapping("/add")
    public BaseResponse<Long> addUser(@RequestBody UserAddRequest userAddRequest, HttpServletRequest httpServletRequest){
        //1.参数校验
        ThrowUtil.throwIf(userAddRequest == null ||httpServletRequest == null ,ErrorCode.PARAMS_ERROR,"传入参数为空");

        //2.用户参数校验
        if(userAddRequest.getUseraccount().length() < 4 || userAddRequest.getUseraccount().length() > 20) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR,"用户账号格式错误");
        }

        //3.管理员身份处理
        if(userAddRequest.getUserrole().equals("管理员")){
            userAddRequest.setUseraccount("admin"+userAddRequest.getUseraccount());
        }

        //3.新增用户
        Users users = new Users();
        BeanUtils.copyProperties(userAddRequest, users);
        String defaultPassword = "12345678";
        users.setUserpassword(defaultPassword);
        boolean save = Userservice.save(users);
        ThrowUtil.throwIf(!save,new BusinessException(ErrorCode.SYSTEM_ERROR,"添加用户失败"));
        return ResultUtil.success(users.getUserid());
    }

    /**
     * 删除用户(管理员功能)
     * @param userDeleteRequest
     * @param httpServletRequest
     * @return
     */
    @PostMapping("/delete")
    public BaseResponse<Boolean> deleteUser(@RequestBody DeleteRequest userDeleteRequest, HttpServletRequest httpServletRequest){
        //1.参数校验
        ThrowUtil.throwIf(userDeleteRequest == null ||httpServletRequest == null ,ErrorCode.PARAMS_ERROR,"传入参数为空");
        ThrowUtil.throwIf(userDeleteRequest.getId() <= 0 ,new BusinessException(ErrorCode.PARAMS_ERROR,"传入用户ID不合法"));

        //2.删除用户
        boolean IsDelete = Userservice.removeById(userDeleteRequest.getId());
        ThrowUtil.throwIf(!IsDelete,new BusinessException(ErrorCode.SYSTEM_ERROR,"删除用户失败"));
        return ResultUtil.success(IsDelete);
    }

    /**
     * 更新用户(管理员功能)
     * @param userUpdateRequest
     * @param httpServletRequest
     * @return
     */
    @PostMapping("/update")
    public BaseResponse<Boolean> updateUser(@RequestBody UserUpdateRequest userUpdateRequest, HttpServletRequest httpServletRequest){
        //1.参数校验
        ThrowUtil.throwIf(userUpdateRequest == null || httpServletRequest == null,new BusinessException(ErrorCode.PARAMS_ERROR,"传入参数为空"));
        ThrowUtil.throwIf(userUpdateRequest.getUserid() <= 0 ,new BusinessException(ErrorCode.PARAMS_ERROR,"传入用户ID不合法"));

        //2.检查用户是否存在
        Users users = Userservice.getById(userUpdateRequest.getUserid());
        ThrowUtil.throwIf(users == null,new BusinessException(ErrorCode.NOT_FOUND,"用户不存在"));

        //3.更新敏感内容记录
        if(!userUpdateRequest.getUserrole().equals(UserConstant.Admin_Role)){
            log.info("用户{}从{}权限修改为{}",userUpdateRequest.getUserid(), users.getUserrole(),userUpdateRequest.getUserrole());
        }
        BeanUtils.copyProperties(userUpdateRequest, users);
        boolean update = Userservice.updateById(users);
        ThrowUtil.throwIf(!update,new BusinessException(ErrorCode.SYSTEM_ERROR,"更新用户失败"));

        //4.获取用户并且更新
        return ResultUtil.success(update);
    }

    /**
     * 编辑用户信息(用户+管理员)
     * @param userEditRequest
     * @return
     */
    @PostMapping("/edit")
    public BaseResponse<Boolean> EditUser(@RequestBody UserEditRequest userEditRequest) {
        //1.参数校验
        ThrowUtil.throwIf(userEditRequest == null ,new BusinessException(ErrorCode.PARAMS_ERROR,"传入参数为空"));

        //2.获取当前用户
        Users loginUsers = Userservice.getById(userEditRequest.getUserid());
        Users users = new Users();
        BeanUtils.copyProperties(userEditRequest, users);

        //3.检验敏感部分
        users.setUserid(loginUsers.getUserid());
        if(users.getUsername().length() >= 10) {
            ThrowUtil.throwIf(true,new BusinessException(ErrorCode.PARAMS_ERROR,"用户名长度不能超过10"));
        }
        if(users.getUserpassword().length() >= 20) {
            ThrowUtil.throwIf(true,new BusinessException(ErrorCode.PARAMS_ERROR,"密码长度不能超过20"));
        }
        //4.执行更新部分
        boolean updatedById = Userservice.updateById(users);
        ThrowUtil.throwIf(!updatedById,ErrorCode.OPERATION_ERROR,"更新用户信息失败");
        return ResultUtil.success(updatedById);
    }

    /**
     * 获取用户列表(管理员功能)
     * @return
     */
    @PostMapping("/list")
    public BaseResponse<List<loginUserVO>> listUserByPage(){
        //2.获取用户信息
        List<Users> list = Userservice.list();
        List<loginUserVO> collect = list.stream().map(user -> {
            return Userservice.getLoginUserVO(user);
        }).collect(Collectors.toList());
        //3.放回用户信息
        return ResultUtil.success(collect);
    }

    @PostMapping("/orders")
    public BaseResponse<List<orders>> getAmount(Long id){
        ThrowUtil.throwIf(id == null,new BusinessException(ErrorCode.PARAMS_ERROR,"传入参数为空"));
        QueryWrapper<orders> queryWrapper = new QueryWrapper<>();

        queryWrapper.eq("UserId", id);
        List<orders> ordersList = orderService.list(queryWrapper);
        return ResultUtil.success(ordersList);
    }
}
