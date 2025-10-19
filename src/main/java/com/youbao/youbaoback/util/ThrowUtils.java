package com.youbao.youbaoback.util;

import com.youbao.youbaoback.exception.BusinessException;
import com.youbao.youbaoback.exception.ErrorCode;
import org.springframework.stereotype.Component;

/**
 * 简化抛异常的代码
 */
@Component
public class ThrowUtils {

    /**
     * 条件成立则抛出异常
     * @param condition 条件
     * @param runtimeException 异常
     */
    public static void throwIf(boolean condition, RuntimeException runtimeException) {
        if (condition) {
            throw runtimeException;
        }
    }

    /**
     * 条件成立则抛出异常
     * @param condition 条件
     * @param errorCode 错误码
     */
    public static void throwIf(boolean condition, ErrorCode errorCode) {
        throwIf(condition, new BusinessException(errorCode));
    }

    /**
     * 条件成立则抛出异常
     * @param condition 条件
     * @param errorCode 错误码
     * @param message 错误信息
     */
    public static void throwIf(boolean condition, ErrorCode errorCode, String message) {
        throwIf(condition, new BusinessException(errorCode, message));
    }

    /**
     * 条件成立则抛出异常
     * @param condition 条件
     * @param message 错误信息
     */
    public void throwIfParamsError(boolean condition, String message) {
        if(condition) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, message);
        }
    }

}
