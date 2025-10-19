package com.youbao.youbaoback;

import org.springframework.util.DigestUtils;

public class Create {
    public static void main(String[] args) {
        String password = "234564576988795780";
        String newPassword = getEncryptPassword(password);
        System.out.println("newPassword = " + newPassword);
    }

    public static String getEncryptPassword(String userPassword) {
        // 加盐，混淆密码
        final String SALT = "ming";
        return DigestUtils.md5DigestAsHex((SALT + userPassword).getBytes());
    }
}
