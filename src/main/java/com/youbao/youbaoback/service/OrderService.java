package com.youbao.youbaoback.service;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.youbao.youbaoback.model.dto.OrderRequest;
import com.youbao.youbaoback.model.entity.Order;
import com.baomidou.mybatisplus.extension.service.IService;
import com.youbao.youbaoback.model.entity.Users;
import com.youbao.youbaoback.model.vo.OrderVO;

import java.util.List;

/**
* @author lenovo
* @description 针对表【order(订单表)】的数据库操作Service
* @createDate 2025-08-12 13:58:21
*/
public interface OrderService extends IService<Order> {

    /**
     * 创建新订单
     * @param orderRequest 订单请求数据
     * @param openId 用户ID
     * @return 订单ID
     */
    long addOrder(OrderRequest orderRequest, String openId);

    /**
     * 获得脱敏后的用户信息
     * @param order 用户对象
     * @return 脱敏后的用户对象
     */
    OrderVO getOrderVO(Order order);

    /**
     * 获取用户订单列表
     * @param orderList 订单列表
     * @return 订单列表
     */
    List<OrderVO> getUserOrders(List<Order> orderList);

    /**
     * 取消订单
     * @param orderId 订单ID
     * @param openId 用户ID
     * @return 是否取消成功
     */
    boolean cancelOrder(Long orderId, Long openId);

    /**
     * 获取订单详情
     * @param orderId 订单ID
     * @param openId 用户ID
     * @return 订单详情
     */
    Order getOrderDetail(Long orderId, Long openId);

    /**
     * 更新订单状态
     * @param orderId 订单ID
     * @param newStatus 新状态
     * @return 是否更新成功
     */
    boolean updateOrderStatus(Long orderId, Integer newStatus);

    /**
     * 获取查询对象
     * @param loginUser
     * @param order
     */
    void checkSpaceAuth(Users loginUser, Order order);

    QueryWrapper<Order> getQueryWrapper(OrderRequest orderRequest);
}
