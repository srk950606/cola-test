package com.tenement.application.extension.impl;

import com.alibaba.cola.extension.Extension;
import com.tenement.application.dto.LoginRequest;
import com.tenement.application.dto.UserResponse;
import com.tenement.application.extension.LoginExtensionPoint;
import com.tenement.domain.User;
import com.tenement.domain.UserRepository;
import com.tenement.infrastructure.component.PasswordEncoder;
import org.springframework.beans.factory.annotation.Autowired;
import java.util.Optional;

/**
 * 邮箱登录扩展实现
 */
@Extension(bizId = "email", useCase = "login", scenario = "")
public class EmailLoginExtension implements LoginExtensionPoint {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Autowired
    public EmailLoginExtension(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public UserResponse login(LoginRequest request) {
        // 根据邮箱查找用户
        User user = getUserByLoginRequest(request);
        
        // 验证密码
        validateLoginCredentials(request, user);
        
        // 转换为响应DTO
        return convertToResponse(user);
    }

    @Override
    public User getUserByLoginRequest(LoginRequest request) {
        Optional<User> userOptional = userRepository.findByEmail(request.getUsername());
        return userOptional.orElseThrow(() -> new IllegalArgumentException("邮箱或密码错误"));
    }

    @Override
    public void validateLoginCredentials(LoginRequest request, User user) {
        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new IllegalArgumentException("邮箱或密码错误");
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