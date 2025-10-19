package com.youbao.youbaoback.service.impl;

import cn.binarywang.wx.miniapp.api.WxMaService;
import cn.binarywang.wx.miniapp.api.impl.WxMaServiceImpl;
import cn.binarywang.wx.miniapp.config.impl.WxMaDefaultConfigImpl;
import com.youbao.youbaoback.service.WxService;
import me.chanjar.weixin.common.error.WxErrorException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.annotation.PostConstruct;

@Service
public class WxServiceImpl implements WxService {
    private WxMaService wxMaService;

    @Value("${wx.miniapp.appid}")
    private String appid;

    @Value("${wx.miniapp.secret}")
    private String secret;

    @PostConstruct
    public void init() {
        // 创建具体的配置实现类
        WxMaDefaultConfigImpl config = new WxMaDefaultConfigImpl();
        config.setAppid(appid);
        config.setSecret(secret);

        wxMaService = new WxMaServiceImpl();
        wxMaService.setWxMaConfig(config);
    }

    @Override
    public WxMaService getWxMaService() {
        return wxMaService;
    }

    @Override
    public String getSessionKeyByCode(String code) throws WxErrorException {
        return wxMaService.jsCode2SessionInfo(code).getSessionKey();
    }

    @Override
    public String getOpenidByCode(String code) throws WxErrorException {
        return wxMaService.jsCode2SessionInfo(code).getOpenid();
    }

    @Override
    public String decryptPhoneNumber(String sessionKey, String encryptedData, String iv) {
        return wxMaService.getUserService().getPhoneNoInfo(sessionKey, encryptedData, iv).getPhoneNumber();
    }
}