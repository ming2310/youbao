package com.youbao.youbaoback.model.dto;

import lombok.Data;

@Data
public class LoginRequest {
    /**
     * 用于获取用户身份的临时凭证
     */
    private String code;

    /**
     * 加密的手机号数据
     */
    private String encryptedData;

    /**
     * 解密手机号所需的向量
     */
    private String iv;
}