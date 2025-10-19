package com.youbao.youbaoback.service;

import cn.binarywang.wx.miniapp.api.WxMaService;
import me.chanjar.weixin.common.error.WxErrorException;

public interface WxService {
    WxMaService getWxMaService();

    String getOpenidByCode(String code) throws WxErrorException;

    String getSessionKeyByCode(String code) throws WxErrorException;

    String decryptPhoneNumber(String sessionKey, String encryptedData, String iv);
}
