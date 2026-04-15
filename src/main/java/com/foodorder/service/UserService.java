package com.foodorder.service;

import com.foodorder.entity.User;

public interface UserService {
    // 用户注册
    boolean register(User user);

    // 用户登录
    User login(String username, String password);

    // 检查用户名是否存在
    boolean isUsernameExists(String username);

    // 检查邮箱是否存在
    boolean isEmailExists(String email);
}