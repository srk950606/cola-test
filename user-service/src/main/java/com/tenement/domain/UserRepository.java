package com.tenement.domain;

import java.util.Optional;

/**
 * 用户仓库接口
 * 定义用户数据的访问方法
 */
public interface UserRepository {

    /**
     * 保存用户
     * @param user 用户实体
     * @return 保存后的用户实体
     */
    User save(User user);

    /**
     * 根据ID查找用户
     * @param id 用户ID
     * @return 用户实体，不存在则返回Optional.empty()
     */
    Optional<User> findById(Long id);

    /**
     * 根据用户名查找用户
     * @param username 用户名
     * @return 用户实体，不存在则返回Optional.empty()
     */
    Optional<User> findByUsername(String username);

    /**
     * 根据邮箱查找用户
     * @param email 邮箱
     * @return 用户实体，不存在则返回Optional.empty()
     */
    Optional<User> findByEmail(String email);

    /**
     * 根据手机号查找用户
     * @param phone 手机号
     * @return 用户实体，不存在则返回Optional.empty()
     */
    Optional<User> findByPhone(String phone);

    /**
     * 检查用户名是否已存在
     * @param username 用户名
     * @return 存在返回true，否则返回false
     */
    boolean existsByUsername(String username);

    /**
     * 检查邮箱是否已存在
     * @param email 邮箱
     * @return 存在返回true，否则返回false
     */
    boolean existsByEmail(String email);
}