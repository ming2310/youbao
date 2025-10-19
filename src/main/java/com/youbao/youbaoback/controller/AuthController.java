package com.youbao.youbaoback.controller;

import com.youbao.youbaoback.common.BaseResponse;
import com.youbao.youbaoback.model.dto.LoginRequest;
import com.youbao.youbaoback.model.vo.LoginUsersVO;
import com.youbao.youbaoback.service.UsersService;
import com.youbao.youbaoback.util.ResultUtils;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;


@RestController
@RequestMapping("/auth")
public class AuthController {

    @Resource
    private UsersService usersService;

    @PostMapping("/wxLogin")
    public BaseResponse<LoginUsersVO> userLoginByWx(@RequestBody LoginRequest loginRequest) {
        LoginUsersVO loginUserVO = usersService.userLogin(loginRequest);
        return ResultUtils.success(loginUserVO);
    }

    @GetMapping("/health")
    public BaseResponse<String> health() {
        return ResultUtils.success("OK");
    }

}