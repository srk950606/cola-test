package com.tenement.application.dto;

import lombok.Data;
import javax.validation.constraints.NotBlank;

/**
 * 扩展登录请求DTO
 * 支持多种登录方式
 */
@Data
public class ExtensionLoginRequest {
    
    /**
     * 登录方式
     * username_password: 用户名密码登录
     * email: 邮箱登录
     * phone: 手机验证码登录
     * qq: QQ登录
     * wechat: 微信登录
     */
    @NotBlank(message = "登录方式不能为空")
    private String loginType;
    
    /**
     * 登录凭证（用户名/邮箱/手机号/openid等）
     */
    @NotBlank(message = "登录凭证不能为空")
    private String principal;
    
    /**
     * 登录密码/验证码等
     */
    private String credentials;
    
    /**
     * 第三方登录的access token
     */
    private String accessToken;
    
    /**
     * 第三方登录的openid
     */
    private String openid;
}