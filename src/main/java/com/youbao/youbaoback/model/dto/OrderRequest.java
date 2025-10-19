package com.youbao.youbaoback.model.dto;

import com.youbao.youbaoback.common.PageRequest;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.math.BigDecimal;

@EqualsAndHashCode(callSuper = true)
@Data
public class OrderRequest extends PageRequest implements Serializable {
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
     * 订单金额
     */
    private BigDecimal price;

    /**
     * 状态:0-待支付,1-已支付,2-已接单,3-已完成,4-已取消
     */
    private Integer status;

}
