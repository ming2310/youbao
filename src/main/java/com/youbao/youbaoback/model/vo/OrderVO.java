package com.youbao.youbaoback.model.vo;

import com.youbao.youbaoback.model.entity.Order;
import lombok.Data; // 新增：Lombok核心注解，自动生成getter/setter
import org.springframework.beans.BeanUtils;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

@Data
public class OrderVO implements Serializable {
    /**
     *
     */
    private Long id;

    /**
     * 手机号
     */
    private String phone;

    /**
     * 取件码
     */
    private String pickupCode;

    /**
     * 宿舍楼号
     */
    private String building;

    /**
     * 寝室号
     */
    private String room;

    /**
     * 包裹大小:0-小,1-中,2-大,3-行李
     */
    private Integer packageSize;

    /**
     * 配送距离(米)
     */
    private Integer distance;

    /**
     * 订单金额
     */
    private BigDecimal price;

    /**
     * 状态:0-待支付,1-已支付,2-已接单,3-已完成,4-已取消
     */
    private Integer status;

    /**
     * 创建时间
     */
    private Date createTime;

    /**
     * 更新时间
     */
    private Date updateTime;

    /**
     *对象转封装类
     */
    public static OrderVO fromOrder(Order order) {
        if (order == null) {
            return null;
        }
        OrderVO orderVO = new OrderVO();
        BeanUtils.copyProperties(order, orderVO);
        return orderVO;
    }
}