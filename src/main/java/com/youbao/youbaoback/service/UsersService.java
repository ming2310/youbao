package com.youbao.youbaoback.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.youbao.youbaoback.model.dto.LoginRequest;
import com.youbao.youbaoback.model.dto.UserQueryRequest;
import com.youbao.youbaoback.model.entity.Users;
import com.baomidou.mybatisplus.extension.service.IService;
import com.youbao.youbaoback.model.vo.LoginUsersVO;
import com.youbao.youbaoback.model.vo.UserVO;

import javax.servlet.http.HttpServletRequest;
import java.util.List;

/**
* @author lenovo
* @description 针对表【users(用户表)】的数据库操作Service
* @createDate 2025-08-10 18:29:02
*/
public interface UsersService extends IService<Users> {

    /**
     * 登录（小程序）
     * @param loginRequest 用户信息
     * @return 登录
     */
    LoginUsersVO userLogin(LoginRequest loginRequest);

    /**
     * 获取当前登录用户（小程序）
     *
     * @param request 用户信息
     * @return
     */
    Users getLoginUser(HttpServletRequest request);

    /**
     * 获取当前登录用户（PC）
     *
     * @param request 用户信息
     * @return
     */
    Users getLoginUserPC(HttpServletRequest request);

    /**
     * 判断是否是管理员
     * @param user 用户
     * @return 管理员
     */
    boolean isAdmin(Users user);

    /**
     * 登录（pc端）
     * @param userAccount 账号
     * @param userPassword 密码
     * @param request 用户信息
     * @return 登录
     */
    LoginUsersVO usersLogin(String userAccount, String userPassword, HttpServletRequest request);

    /**
     * 获得脱敏后的用户信息
     *
     * @param user 用户信息
     * @return
     */
    UserVO getUserVO(Users user);

    /**
     * 获取加密后的密码
     *
     * @param userPassword 用户密码
     * @return 加密后的密码
     */
    String getEncryptPassword(String userPassword);

    /**
     * 获取脱敏类的用户信息
     *
     * @param user 用户
     * @return 脱敏后的用户信息
     */
    LoginUsersVO getLoginUserVo(Users user);

    QueryWrapper<Users> getQueryWrapper(UserQueryRequest userQueryRequest);

    /**
     * 用户注销
     * @param request 用户信息
     * @return 注销
     */
    boolean userLogout(HttpServletRequest request);

    List<UserVO> getUserVOList(List<Users> users);
}
