package com.youbao.youbaoback.model.vo;

import java.io.Serializable;
import java.util.Date;

import com.youbao.youbaoback.model.entity.Users;
import lombok.Data;
import org.springframework.beans.BeanUtils;


/**
 * 已登录用户视图（脱敏）
 */
@Data
public class LoginUsersVO implements Serializable {
    /**
     * 用户id
     */
    private Long id;

    /**
     * 昵称
     */
    private String nickname;

    /**
     * 头像URL
     */
    private String avatarUrl;

    /**
     * 状态:0-禁用,1-正常
     */
    private Integer status;

    /**
     * 
     */
    private Date createTime;

    /**
     * 
     */
    private Date updateTime;


    /**
     * 用户角色：user/admin
     */
    private String userRole;

    /**
     * 令牌
     */
    private String token;

    public static LoginUsersVO fromUser(Users user) {
        if (user == null) {
            return null;
        }
        LoginUsersVO loginUserVO = new LoginUsersVO();
        BeanUtils.copyProperties(user, loginUserVO);
        return loginUserVO;
    }
}