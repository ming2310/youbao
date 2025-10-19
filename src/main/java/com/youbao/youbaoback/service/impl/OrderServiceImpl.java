package com.youbao.youbaoback.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.ObjUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.youbao.youbaoback.exception.BusinessException;
import com.youbao.youbaoback.exception.ErrorCode;
import com.youbao.youbaoback.model.dto.OrderRequest;
import com.youbao.youbaoback.model.entity.Order;
import com.youbao.youbaoback.model.entity.Users;
import com.youbao.youbaoback.model.vo.OrderVO;
import com.youbao.youbaoback.service.OrderService;
import com.youbao.youbaoback.mapper.OrderMapper;
import com.youbao.youbaoback.service.UsersService;
import com.youbao.youbaoback.util.ThrowUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

/**
* @author lenovo
* @description 针对表【order(订单表)】的数据库操作Service实现
* @createDate 2025-08-12 13:58:21
*/
@Service
@Slf4j
public class OrderServiceImpl extends ServiceImpl<OrderMapper, Order>
    implements OrderService{

    @Resource
    private UsersService usersService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public long addOrder(OrderRequest orderRequest, String openId) {
        //1.验证请求参数
        vaildateOrderRequest(orderRequest);

        //2.获取当前用户
        Users user = usersService.getById(openId);
        if (user == null) {
            throw new BusinessException(ErrorCode.NOT_LOGIN_ERROR, "用户不存在");
        }

        //3.创建订单实体
        Order order = new Order();
        BeanUtils.copyProperties(orderRequest, order);
        order.setOpenId(openId);
        order.setStatus(0);
        order.setCreateTime(new Date());
        order.setUpdateTime(new Date());
        //计算配送距离
        Integer distance = calculateDeliveryDistance(order);
        order.setDistance(distance);
        //计算订单价格
        BigDecimal price = calculateOrderPrice(order);
        order.setPrice(price);

        boolean result = this.save(order);
        if (!result) {
            throw new BusinessException(ErrorCode.OPERATION_ERROR, "订单创建失败");
        }
        return order.getId();
    }


    /**
     * 获得脱敏的订单信息
     *
     * @param
     * @return
     */
    @Override
    public OrderVO getOrderVO(Order order) {
        if (order == null) {
            return null;
        }
        OrderVO orderVO = new OrderVO();
        BeanUtil.copyProperties(order, orderVO);
        return orderVO;
    }

    @Override
    public List<OrderVO> getUserOrders(List<Order> orderList) {
        if (CollUtil.isEmpty(orderList)) {
            return new ArrayList<>();
        }
        return orderList.stream()
                .map(this::getOrderVO)
                .collect(Collectors.toList());
    }

    @Override
    public boolean cancelOrder(Long orderId, Long openId) {
        ThrowUtils.throwIf(orderId == null || openId == null, ErrorCode.PARAMS_ERROR);

        Order order = this.getById(orderId);
        if (order == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND_ERROR, "订单不存在");
        }

        // 验证订单所属用户
        if (!order.getOpenId().equals(openId)) {
            throw new BusinessException(ErrorCode.OPERATION_ERROR, "无权操作此订单");
        }

        // 只有待支付和已支付订单可以取消
        if (order.getStatus() > 1) {
            throw new BusinessException(ErrorCode.OPERATION_ERROR, "订单已接单，无法取消");
        }

        // 更新订单状态
        Order updateOrder = new Order();
        updateOrder.setId(orderId);
        updateOrder.setStatus(4); // 已取消
        updateOrder.setUpdateTime(new Date());

        boolean result = this.updateById(updateOrder);
        if (result) {
            log.info("订单取消成功，订单ID: {}, 用户ID: {}", orderId, openId);
            // TODO: 如果需要退款，在这里添加退款逻辑
        }

        return result;
    }

    @Override
    public Order getOrderDetail(Long orderId, Long openId) {
        ThrowUtils.throwIf(orderId == null || openId == null, ErrorCode.PARAMS_ERROR);

        Order order = this.getById(orderId);
        if (order == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND_ERROR, "订单不存在");
        }

        // 验证订单所属用户
        if (!order.getOpenId().equals(openId)) {
            throw new BusinessException(ErrorCode.OPERATION_ERROR, "无权查看此订单");
        }

        return order;
    }

    @Override
    public boolean updateOrderStatus(Long orderId, Integer newStatus) {
        ThrowUtils.throwIf(orderId == null || newStatus == null, ErrorCode.PARAMS_ERROR);

        Order order = this.getById(orderId);
        if (order == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND_ERROR, "订单不存在");
        }
        // 验证状态转换是否合法
        validateStatusTransition(order.getStatus(), newStatus);

        Order updateOrder = new Order();
        updateOrder.setId(orderId);
        updateOrder.setStatus(newStatus);
        updateOrder.setUpdateTime(new Date());

        return this.updateById(updateOrder);
    }

    private BigDecimal calculateOrderPrice(Order order) {
        // 基础价格
        BigDecimal basePrice;
        switch (order.getPackageSize()) {
            case 0: // 小包裹
                basePrice = new BigDecimal("1.8");
                break;
            case 1: // 中包裹
                basePrice = new BigDecimal("2.8");
                break;
            case 2: // 大包裹
                basePrice = new BigDecimal("4.8");
                break;
            case 3: // 行李
                basePrice = new BigDecimal("12.8");
                break;
            default:
                throw new BusinessException(ErrorCode.SYSTEM_ERROR, "包裹大小值无效");
        }

        // 距离附加费（每100米0.5元）
        BigDecimal distanceFee = new BigDecimal(order.getDistance())
                .divide(new BigDecimal("100"), 2, BigDecimal.ROUND_UP)
                .multiply(new BigDecimal("0.5"));

        // 总价 = 基础价格 + 距离附加费
        return basePrice.add(distanceFee);
    }



    private Integer calculateDeliveryDistance(Order order) {
        //todo 根据寝室楼计算距离
        //现获得是几号楼

        return null;
    }

    private void vaildateOrderRequest(OrderRequest orderRequest) {
        ThrowUtils.throwIf(orderRequest == null, ErrorCode.PARAMS_ERROR, "订单参数不能为空");
        ThrowUtils.throwIf(StrUtil.isBlank(orderRequest.getPickupCode()), ErrorCode.PARAMS_ERROR, "取件码为空");
        ThrowUtils.throwIf(StrUtil.isBlank(orderRequest.getBuilding()), ErrorCode.PARAMS_ERROR, "宿舍号不能为空");
        ThrowUtils.throwIf(StrUtil.isBlank(orderRequest.getRoom()), ErrorCode.PARAMS_ERROR, "寝室号不能为空");
        ThrowUtils.throwIf(orderRequest.getPackageSize() == null, ErrorCode.PARAMS_ERROR, "包裹大小不能为空");

        //验证包裹大小范围
        if(orderRequest.getPackageSize() < 0 || orderRequest.getPackageSize() > 3) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "包裹选择出错");
        }
    }
    private void validateStatusTransition(Integer currentStatus, Integer newStatus) {
        // 状态转换验证
        boolean validTransition = false;

        switch (currentStatus) {
            case 0: // 待支付 -> 已支付
                validTransition = (newStatus == 1);
                break;
            case 1: // 已支付 -> 已接单
                validTransition = (newStatus == 2);
                break;
            case 2: // 已接单 -> 已完成
                validTransition = (newStatus == 3);
                break;
            case 4: // 已取消 -> 不允许再修改
                validTransition = false;
                break;
        }

        if (!validTransition) {
            throw new BusinessException(ErrorCode.OPERATION_ERROR,
                    "订单状态转换无效: " + currentStatus + " -> " + newStatus);
        }
    }

    @Override
    public void checkSpaceAuth(Users loginUser, Order order) {
        // 仅本人或管理员可编辑
        if (!order.getOpenId().equals(loginUser.getOpenid()) && !usersService.isAdmin(loginUser)) {
            throw new BusinessException(ErrorCode.NO_AUTH_ERROR);
        }
    }

    @Override
    public QueryWrapper<Order> getQueryWrapper(OrderRequest orderRequest) {
        QueryWrapper<Order> queryWrapper = new QueryWrapper<>();
        if (orderRequest == null) {
            return queryWrapper;
        }
        //从对象中取值
        Long orderId = orderRequest.getId();
        String pickupCode = orderRequest.getPickupCode();
        String building = orderRequest.getBuilding();
        String room = orderRequest.getRoom();
        Integer packageSize = orderRequest.getPackageSize();
        BigDecimal price = orderRequest.getPrice();
        Integer status = orderRequest.getStatus();
        String sortField = orderRequest.getSortField();
        String sortOrder = orderRequest.getSortOrder();
        //从多字段种搜索
        queryWrapper.eq(ObjUtil.isNotNull(orderId), "id", orderId);
        queryWrapper.eq(StrUtil.isNotBlank(pickupCode), "pickupCode", pickupCode);
        queryWrapper.eq(StrUtil.isNotBlank(building), "building", building);
        queryWrapper.eq(StrUtil.isNotBlank(room), "room", room);
        queryWrapper.eq(ObjUtil.isNotNull(packageSize), "packageSize", packageSize);
        queryWrapper.eq(ObjUtil.isNotNull(status), "status", status);
        queryWrapper.orderBy(StrUtil.isNotEmpty(sortField), sortOrder.equals("ascend"), sortField);
        return queryWrapper;
    }
}




