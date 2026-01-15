package com.tenement.application.extension.impl;

import com.alibaba.cola.extension.Extension;
import com.tenement.application.dto.LoginRequest;
import com.tenement.application.dto.UserResponse;
import com.tenement.application.extension.LoginExtensionPoint;
import com.tenement.domain.User;
import com.tenement.domain.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import java.util.Optional;

/**
 * 手机验证码登录扩展实现
 */
@Extension(bizId = "phone", useCase = "login", scenario = "")
public class PhoneLoginExtension implements LoginExtensionPoint {

    private final UserRepository userRepository;

    @Autowired
    public PhoneLoginExtension(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public UserResponse login(LoginRequest request) {
        // 根据手机号查找用户
        User user = getUserByLoginRequest(request);
        
        // 验证验证码（这里简化实现，实际项目中需要从缓存获取验证码）
        validateLoginCredentials(request, user);
        
        // 转换为响应DTO
        return convertToResponse(user);
    }

    @Override
    public User getUserByLoginRequest(LoginRequest request) {
        Optional<User> userOptional = userRepository.findByPhone(request.getUsername());
        return userOptional.orElseThrow(() -> new IllegalArgumentException("手机号不存在"));
    }

    @Override
    public void validateLoginCredentials(LoginRequest request, User user) {
        // 模拟验证码验证
        // 实际项目中应该从Redis等缓存中获取验证码进行验证
        if (!"123456".equals(request.getPassword())) {
            throw new IllegalArgumentException("验证码错误");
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