package com.tenement.application.service;

import com.tenement.application.dto.LoginRequest;
import com.tenement.application.dto.RegisterRequest;
import com.tenement.application.dto.UserResponse;

/**
 * 用户服务接口
 * 定义用户相关的业务逻辑
 */
public interface UserService {

    /**
     * 用户注册
     * @param request 注册请求
     * @return 用户响应
     */
    UserResponse register(RegisterRequest request);

    /**
     * 用户登录
     * @param request 登录请求
     * @return 用户响应
     */
    UserResponse login(LoginRequest request);
}