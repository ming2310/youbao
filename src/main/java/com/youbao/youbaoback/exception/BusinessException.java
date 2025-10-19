package com.youbao.youbaoback.exception;

import lombok.Getter;

/**
 * 自定义错误处理
 */
@Getter
public class BusinessException extends RuntimeException {

    /**
     * 错误码
     */
    private int code;


    public BusinessException(String message, int code) {
        super(message);
        this.code = code;
    }

    public BusinessException(ErrorCode errorCode) {
        super(errorCode.getMessage());
        this.code = errorCode.getCode();
    }

    public BusinessException(ErrorCode errorCode, String message) {
        super(message);
        this.code = errorCode.getCode();
    }
}
