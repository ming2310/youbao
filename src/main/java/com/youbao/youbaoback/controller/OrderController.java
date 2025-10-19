package com.youbao.youbaoback.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.youbao.youbaoback.common.BaseResponse;
import com.youbao.youbaoback.exception.ErrorCode;
import com.youbao.youbaoback.model.dto.OrderRequest;
import com.youbao.youbaoback.model.entity.Order;
import com.youbao.youbaoback.model.entity.Users;
import com.youbao.youbaoback.model.vo.OrderVO;
import com.youbao.youbaoback.service.OrderService;
import com.youbao.youbaoback.service.UsersService;
import com.youbao.youbaoback.util.ResultUtils;
import com.youbao.youbaoback.util.ThrowUtils;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.util.List;

@RestController
@RequestMapping("/order")
public class OrderController {

    @Resource
    private OrderService orderService;

    @Resource
    private UsersService usersService;

    @PostMapping("/add")
    public BaseResponse<Long> addOrder(@RequestBody OrderRequest orderRequest, HttpServletRequest request) {
        // 获取当前登录用户
        Users loginUser = usersService.getLoginUser(request);
        ThrowUtils.throwIf(loginUser == null, ErrorCode.NOT_LOGIN_ERROR);
        long orderId = orderService.addOrder(orderRequest, loginUser.getOpenid());
        return ResultUtils.success(orderId);
    }


    /**
     * 获取用户订单列表（仅管理员可用）
     */
    @PostMapping("/list/page/vo")
    public BaseResponse<Page<OrderVO>> listOrderVOByPage(@RequestBody OrderRequest orderRequest) {
        ThrowUtils.throwIf(orderRequest == null, ErrorCode.PARAMS_ERROR);
        long current = orderRequest.getCurrent();
        long pageSize = orderRequest.getPageSize();
        Page<Order> userPage = orderService.page(new Page<>(current, pageSize),
                orderService.getQueryWrapper(orderRequest));
        Page<OrderVO> orderVOPage = new Page<>(current, pageSize, userPage.getTotal());
        List<OrderVO> userVOList = orderService.getUserOrders(userPage.getRecords());
        orderVOPage.setRecords(userVOList);
        return ResultUtils.success(orderVOPage);
    }


    /**
     * 取消订单
     */
    @PostMapping("/cancel/{orderId}")
    public BaseResponse<Boolean> cancelOrder(@PathVariable Long orderId, HttpServletRequest request) {
        // 获取当前登录用户
        Users loginUser = usersService.getLoginUser(request);
        ThrowUtils.throwIf(loginUser == null, ErrorCode.NOT_LOGIN_ERROR);

        boolean result = orderService.cancelOrder(orderId, loginUser.getId());
        return ResultUtils.success(result);
    }

    /**
     * 获取订单详情
     */
    @GetMapping("/detail/{orderId}")
    public BaseResponse<OrderVO> getOrderDetail(@PathVariable Long orderId, HttpServletRequest request) {
        // 获取当前登录用户
        Users loginUser = usersService.getLoginUser(request);
        ThrowUtils.throwIf(loginUser == null, ErrorCode.NOT_LOGIN_ERROR);

        OrderVO order = OrderVO.fromOrder(orderService.getOrderDetail(orderId, loginUser.getId()));
        return ResultUtils.success(order);
    }

    /**
     * 管理员更新订单状态
     */
    @PostMapping("/updateStatus")
    public BaseResponse<Boolean> updateOrderStatus(
            @RequestParam Long orderId,
            @RequestParam Integer newStatus) {
        // 此接口通常需要管理员权限
        boolean result = orderService.updateOrderStatus(orderId, newStatus);
        return ResultUtils.success(result);
    }
}
