package com.tenement.application.extension;

import com.alibaba.cola.extension.ExtensionPointI;
import com.tenement.application.dto.LoginRequest;
import com.tenement.application.dto.UserResponse;
import com.tenement.domain.User;

/**
 * 登录扩展点
 * 实现不同的登录方式扩展
 */
public interface LoginExtensionPoint extends ExtensionPointI {

    /**
     * 执行登录逻辑
     * @param request 登录请求
     * @return 用户响应
     */
    UserResponse login(LoginRequest request);

    /**
     * 根据登录请求获取用户
     * @param request 登录请求
     * @return 用户信息
     */
    User getUserByLoginRequest(LoginRequest request);

    /**
     * 验证登录凭证
     * @param request 登录请求
     * @param user 用户信息
     */
    void validateLoginCredentials(LoginRequest request, User user);
}