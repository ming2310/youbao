package com.youbao.youbaoback.model.enums;

import cn.hutool.core.util.ObjUtil;
import lombok.Getter;

/**
 * 订单审核状态枚举类
 */
@Getter
public enum OrderStatusEnum {

    REVIEWING("待审核", 0),
    PASS("通过", 1),
    REJECT("拒绝", 2);

    private final String text;

    private final int value;

    OrderStatusEnum(String text, int value) {
        this.text = text;
        this.value = value;
    }

    /**
     * 根据 value 获取枚举
     *
     * @param value 枚举值的 value
     * @return 枚举值
     */
    public static OrderStatusEnum getEnumByValue(Integer value) {
        if (ObjUtil.isEmpty(value)) {
            return null;
        }
        for (OrderStatusEnum orderStatusEnum : OrderStatusEnum.values()) {
            if (orderStatusEnum.value == value) {
                return orderStatusEnum;
            }
        }
        return null;
    }
}
