package com.youbao.youbaoback.model.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 订单表
 * @TableName order
 */
@TableName(value ="`order`")
@Data
public class Order {
    /**
     * 
     */
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    /**
     * 用户ID
     */
    private String openId;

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
     * 
     */
    private Date createTime;

    /**
     * 
     */
    private Date updateTime;

    /**
     * 是否删除
     */
    @TableLogic
    private Integer isDelete;
}