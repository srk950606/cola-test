package com.tenement.application.service;

import com.alibaba.cola.extension.BizScenario;
import com.alibaba.cola.extension.ExtensionExecutor;
import com.tenement.application.dto.ExtensionLoginRequest;
import com.tenement.application.dto.LoginRequest;
import com.tenement.application.dto.UserResponse;
import com.tenement.application.extension.LoginExtensionPoint;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 扩展登录服务
 * 用于协调和调用不同的登录扩展实现
 */
@Service
public class ExtensionLoginService {

    private final ExtensionExecutor extensionExecutor;

    @Autowired
    public ExtensionLoginService(ExtensionExecutor extensionExecutor) {
        this.extensionExecutor = extensionExecutor;
    }

    /**
     * 执行扩展登录
     * @param request 扩展登录请求
     * @return 用户响应
     */
    public UserResponse extensionLogin(ExtensionLoginRequest request) {
        // 将扩展登录请求转换为标准登录请求
        LoginRequest loginRequest = convertToLoginRequest(request);
        
        // 根据登录类型调用对应的扩展点
        return extensionExecutor.execute(
                LoginExtensionPoint.class,
                BizScenario.valueOf(request.getLoginType(), "login", ""),
                extensionPoint -> extensionPoint.login(loginRequest)
        );
    }
    
    /**
     * 将扩展登录请求转换为标准登录请求
     */
    private LoginRequest convertToLoginRequest(ExtensionLoginRequest request) {
        LoginRequest loginRequest = new LoginRequest();
        loginRequest.setUsername(request.getPrincipal());
        loginRequest.setPassword(request.getCredentials());
        return loginRequest;
    }
}