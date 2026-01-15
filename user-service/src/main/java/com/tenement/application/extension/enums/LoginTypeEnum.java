package com.tenement.application.extension.enums;

/**
 * 登录方式枚举
 */
public enum LoginTypeEnum {
    USERNAME_PASSWORD("username_password", "用户名密码登录"),
    EMAIL("email", "邮箱登录"),
    PHONE("phone", "手机验证码登录"),
    QQ("qq", "QQ登录"),
    WECHAT("wechat", "微信登录");

    private final String code;
    private final String name;

    LoginTypeEnum(String code, String name) {
        this.code = code;
        this.name = name;
    }

    public String getCode() {
        return code;
    }

    public String getName() {
        return name;
    }

    public static LoginTypeEnum getByCode(String code) {
        for (LoginTypeEnum type : values()) {
            if (type.getCode().equals(code)) {
                return type;
            }
        }
        return null;
    }
}