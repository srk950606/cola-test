package com.tenement.application.extension.impl;

import com.alibaba.cola.extension.Extension;
import com.tenement.application.dto.LoginRequest;
import com.tenement.application.dto.UserResponse;
import com.tenement.application.extension.LoginExtensionPoint;
import com.tenement.domain.User;
import com.tenement.domain.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * QQ登录扩展实现
 */
@Extension(bizId = "qq", useCase = "login", scenario = "")
public class QQLoginExtension implements LoginExtensionPoint {

    private final UserRepository userRepository;

    @Autowired
    public QQLoginExtension(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public UserResponse login(LoginRequest request) {
        // 根据QQ OpenID查找用户（这里简化实现）
        User user = getUserByLoginRequest(request);
        
        // 验证QQ登录凭证
        validateLoginCredentials(request, user);
        
        // 转换为响应DTO
        return convertToResponse(user);
    }

    @Override
    public User getUserByLoginRequest(LoginRequest request) {
        // 模拟根据QQ OpenID查找用户
        // 实际项目中应该从数据库或第三方服务获取
        // 这里简化实现，返回一个模拟用户
        User user = new User();
        user.setId(1L);
        user.setUsername("qq_user_" + request.getUsername());
        user.setEmail("qq_user@example.com");
        user.setPhone(null);
        user.setNickname("QQ用户");
        user.setStatus(1);
        return user;
    }

    @Override
    public void validateLoginCredentials(LoginRequest request, User user) {
        // 验证QQ登录凭证
        // 实际项目中应该调用QQ开放平台API验证access_token和openid
        if (request.getPassword() == null || request.getPassword().isEmpty()) {
            throw new IllegalArgumentException("QQ登录凭证无效");
        }
        
        // 检查用户状态
        if (!user.isEnabled()) {
            throw new IllegalArgumentException("用户已被禁用");
        }
    }
    
    private UserResponse convertToResponse(User user) {
        return new UserResponse(
                user.getId(),
                user.getUsername(),
                user.getEmail(),
                user.getPhone(),
                user.getNickname(),
                user.getStatus(),
                user.getCreatedAt(),
                user.getUpdatedAt()
        );
    }
}