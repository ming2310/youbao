package com.youbao.youbaoback.model.enums;

public enum OrderEnum {
    /**
     * 待支付状态
     */
    PENDING_PAYMENT(0, "待支付"),

    /**
     * 已支付状态
     */
    PAID(1, "已支付"),

    /**
     * 已接单状态
     */
    ACCEPTED(2, "已接单"),

    /**
     * 已完成状态
     */
    COMPLETED(3, "已完成"),

    /**
     * 已取消状态
     */
    CANCELLED(4, "已取消");

    /**
     * 状态编码
     */
    private final Integer code;

    /**
     * 状态描述
     */
    private final String description;

    /**
     * 构造方法
     * @param code 状态编码
     * @param description 状态描述
     */
    OrderEnum(Integer code, String description) {
        this.code = code;
        this.description = description;
    }

    /**
     * 根据编码获取枚举实例
     * @param code 状态编码
     * @return 对应的枚举实例
     */
    public static OrderEnum getByCode(Integer code) {
        for (OrderEnum orderEnum : values()) {
            if (orderEnum.code.equals(code)) {
                return orderEnum;
            }
        }
        return null;
    }

    // getter方法
    public Integer getCode() {
        return code;
    }

    public String getDescription() {
        return description;
    }
}
