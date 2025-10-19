package com.youbao.youbaoback.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.ObjUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.youbao.youbaoback.constant.UserConstant;
import com.youbao.youbaoback.exception.BusinessException;
import com.youbao.youbaoback.exception.ErrorCode;
import com.youbao.youbaoback.model.dto.LoginRequest;
import com.youbao.youbaoback.model.dto.UserQueryRequest;
import com.youbao.youbaoback.model.entity.Users;
import com.youbao.youbaoback.model.enums.UserRoleEnum;
import com.youbao.youbaoback.model.vo.LoginUsersVO;
import com.youbao.youbaoback.mapper.UsersMapper;
import com.youbao.youbaoback.model.vo.UserVO;
import com.youbao.youbaoback.service.UsersService;
import com.youbao.youbaoback.service.WxService;
import com.youbao.youbaoback.util.JwtUtils;
import lombok.extern.slf4j.Slf4j;
import me.chanjar.weixin.common.error.WxErrorException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.util.DigestUtils;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Slf4j
public class UsersServiceImpl extends ServiceImpl<UsersMapper, Users>
        implements UsersService {

    @Resource
    private JwtUtils jwtUtils;

    @Resource
    private WxService wxService;

    @Override
    public LoginUsersVO userLogin(LoginRequest loginRequest) {
        // 1. 校验请求参数
        if (loginRequest == null || StrUtil.isBlank(loginRequest.getCode())) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "参数错误");
        }

        try {
            // 2. 使用code换取session_key和openid
            String code = loginRequest.getCode();
            String openid = wxService.getOpenidByCode(code);
            String sessionKey = wxService.getSessionKeyByCode(code);

            // 3. 查找或创建用户
            QueryWrapper<Users> queryWrapper = new QueryWrapper<>();
            queryWrapper.eq("openid", openid);
            Users user = this.getOne(queryWrapper);

            boolean isNewUser = false;
            if (user == null) {
                // 新用户创建
                user = new Users();
                user.setOpenid(openid);
                user.setSessionKey(sessionKey);
                user.setNickname("微信用户");
                user.setStatus(1); // 正常状态
                user.setUserRole("user");
                user.setCreateTime(LocalDateTime.now());
                user.setUpdateTime(LocalDateTime.now());
                this.save(user);
                isNewUser = true;
            } else {
                // 更新session_key
                user.setSessionKey(sessionKey);
                user.setUpdateTime(LocalDateTime.now());
                this.updateById(user);
            }

            // 4. 如果有手机号信息，绑定手机号
            if (StrUtil.isNotBlank(loginRequest.getEncryptedData()) &&
                    StrUtil.isNotBlank(loginRequest.getIv())) {
                try {
                    String phoneNumber = wxService.decryptPhoneNumber(
                            sessionKey,
                            loginRequest.getEncryptedData(),
                            loginRequest.getIv()
                    );
                    user.setPhone(phoneNumber);
                    this.updateById(user);
                } catch (Exception e) {
                    // 手机号解密失败，不影响登录
                    // 可以记录日志，但不要中断登录流程
                }
            }

            // 5. 生成JWT token
            String token = jwtUtils.generateToken(String.valueOf(user.getId()));

            // 6. 构建返回对象
            LoginUsersVO loginUserVO = new LoginUsersVO();
            loginUserVO.setId(user.getId());
            loginUserVO.setNickname(user.getNickname());
            loginUserVO.setAvatarUrl(user.getAvatarUrl());
            loginUserVO.setUserRole(user.getUserRole());
            loginUserVO.setToken(token);
            return loginUserVO;

        } catch (WxErrorException e) {
            throw new BusinessException(ErrorCode.SYSTEM_ERROR, "微信登录失败: " + e.getMessage());
        } catch (Exception e) {
            throw new BusinessException(ErrorCode.SYSTEM_ERROR, "系统错误: " + e.getMessage());
        }
    }

    @Override
    public Users getLoginUser(HttpServletRequest request) {
        // 从SecurityContext中获取当前登录用户
        UsernamePasswordAuthenticationToken authentication =
                (UsernamePasswordAuthenticationToken) SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null || authentication.getPrincipal() == null) {
            throw new BusinessException(ErrorCode.NOT_LOGIN_ERROR);
        }

        // 这里的principal应为用户ID或openid（取决于JwtAuthFilter中存入的内容）
        String userIdentifier = (String) authentication.getPrincipal();

        // 根据标识查询用户（优先用userId，其次用openid）
        Users currentUser;
        try {
            // 尝试用userId查询（如果JWT中存的是userId）
            Long userId = Long.parseLong(userIdentifier);
            currentUser = this.getById(userId);
        } catch (NumberFormatException e) {
            // 用openid查询（如果JWT中存的是openid）
            currentUser = this.lambdaQuery()
                    .eq(Users::getOpenid, userIdentifier)
                    .one();
        }

        if (currentUser == null || currentUser.getIsDelete() == 1) {
            throw new BusinessException(ErrorCode.NOT_LOGIN_ERROR);
        }

        return currentUser;
    }

    @Override
    public Users getLoginUserPC(HttpServletRequest request) {
        // 判断是否已经登录
        Object userObj = request.getSession().getAttribute(UserConstant.USER_LOGIN_STATE);
        Users currentUser = (Users) userObj;
        if (currentUser == null || currentUser.getId() == null) {
            throw new BusinessException(ErrorCode.NOT_LOGIN_ERROR);
        }
        // 从数据库中查询（追求性能的话可以注释，直接返回上述结果）
        Long userId = currentUser.getId();
        currentUser = this.getById(userId);
        if (currentUser == null) {
            throw new BusinessException(ErrorCode.NOT_LOGIN_ERROR);
        }
        return currentUser;
    }

    @Override
    public boolean isAdmin(Users user) {
        return user != null && UserRoleEnum.ADMIN.getValue().equals(user.getUserRole());
    }

    @Override
    public LoginUsersVO usersLogin(String userAccount, String userPassword, HttpServletRequest request) {
        // 1. 校验
        if (StrUtil.hasBlank(userAccount, userPassword)) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "参数为空");
        }
        if (userAccount.length() < 11) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "用户账号错误");
        }
        if (userPassword.length() < 10) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "用户密码错误");
        }
        // 2. 对用户传递的密码进行加密
        String encryptPassword = getEncryptPassword(userPassword);
        // 3. 查询数据库中的用户是否存在

        QueryWrapper<Users> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("phone", userAccount);
        queryWrapper.eq("openid", encryptPassword);
        queryWrapper.eq("userRole", UserRoleEnum.ADMIN.getValue());
        Users user = this.baseMapper.selectOne(queryWrapper);
        // 不存在，抛异常
        if (user == null) {
            log.info("user login failed, userAccount cannot match userPassword");
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "用户不存在或者密码错误");
        }
        // 4. 保存用户的登录态
        request.getSession().setAttribute(UserConstant.USER_LOGIN_STATE, user);
        return this.getLoginUserVo(user);
    }

    @Override
    public QueryWrapper<Users> getQueryWrapper(UserQueryRequest userQueryRequest) {
        QueryWrapper<Users> queryWrapper = new QueryWrapper<>();
        if (userQueryRequest == null) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "请求参数为空");
        }
        Long id = userQueryRequest.getId();
        String nickname = userQueryRequest.getNickname();
        String phone = userQueryRequest.getPhone();
        String userRole = userQueryRequest.getUserRole();
        String sortField = userQueryRequest.getSortField();
        String sortOrder = userQueryRequest.getSortOrder();
        queryWrapper.eq(ObjUtil.isNotNull(id), "id", id);
        queryWrapper.eq(StrUtil.isNotBlank(userRole), "userRole", userRole);
        queryWrapper.eq(StrUtil.isNotBlank(phone), "phone", phone);
        queryWrapper.like(StrUtil.isNotBlank(nickname), "nickname", nickname);
        queryWrapper.orderBy(StrUtil.isNotEmpty(sortField), sortOrder.equals("ascend"), sortField);
        return queryWrapper;
    }

    @Override
    public boolean userLogout(HttpServletRequest request) {
        // 判断是否已经登录
        Object userObj = request.getSession().getAttribute(UserConstant.USER_LOGIN_STATE);
        if (userObj == null) {
            throw new BusinessException(ErrorCode.OPERATION_ERROR, "未登录");
        }
        // 移除登录态
        request.getSession().removeAttribute(UserConstant.USER_LOGIN_STATE);
        return true;
    }

    @Override
    public List<UserVO> getUserVOList(List<Users> usersList) {
        if (CollUtil.isEmpty(usersList)){
            return new ArrayList<>();
        }
        return usersList.stream().map(this::getUserVO).collect(Collectors.toList());
    }

    @Override
    public UserVO getUserVO(Users user) {
        if (user == null) {
            return null;
        }
        UserVO userVO = new UserVO();
        BeanUtil.copyProperties(user, userVO);
        return userVO;
    }

    @Override
    public String getEncryptPassword(String userPassword) {
        // 加盐，混淆密码
        final String SALT = "ming";
        return DigestUtils.md5DigestAsHex((SALT + userPassword).getBytes());
    }


    @Override
    public LoginUsersVO getLoginUserVo(Users user) {
        if (user == null) {
            return null;
        }
        LoginUsersVO loginUserVO = new LoginUsersVO();
        BeanUtil.copyProperties(user, loginUserVO);
        return loginUserVO;
    }
}