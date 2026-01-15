package com.tenement.adapter.api;

import com.tenement.application.dto.ApiResponse;
import com.tenement.application.dto.ExtensionLoginRequest;
import com.tenement.application.dto.LoginRequest;
import com.tenement.application.dto.RegisterRequest;
import com.tenement.application.dto.UserResponse;
import com.tenement.application.service.ExtensionLoginService;
import com.tenement.application.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 用户API控制器
 * 处理用户登录和注册请求
 */
@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;
    private final ExtensionLoginService extensionLoginService;

    @Autowired
    public UserController(UserService userService, ExtensionLoginService extensionLoginService) {
        this.userService = userService;
        this.extensionLoginService = extensionLoginService;
    }

    /**
     * 用户注册接口
     */
    @PostMapping("/register")
    public ApiResponse<UserResponse> register(@Validated @RequestBody RegisterRequest request) {
        UserResponse user = userService.register(request);
        return ApiResponse.success("注册成功", user);
    }

    /**
     * 用户登录接口
     */
    @PostMapping("/login")
    public ApiResponse<UserResponse> login(@Validated @RequestBody LoginRequest request) {
        UserResponse user = userService.login(request);
        return ApiResponse.success("登录成功", user);
    }

    /**
     * 扩展登录接口（支持多种登录方式）
     */
    @PostMapping("/extension/login")
    public ApiResponse<UserResponse> extensionLogin(@Validated @RequestBody ExtensionLoginRequest request) {
        UserResponse user = extensionLoginService.extensionLogin(request);
        return ApiResponse.success("登录成功", user);
    }
}