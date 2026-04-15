package com.foodorder.service.impl;

import com.foodorder.entity.User;
import com.foodorder.mapper.UserMapper;
import com.foodorder.service.UserService;
import com.foodorder.util.SecurityUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserServiceImpl implements UserService {

    @Autowired
    private UserMapper userMapper;

    @Override
    @Transactional
    public boolean register(User user) {
        // 检查用户名是否已存在
        if (isUsernameExists(user.getUsername())) {
            return false;
        }

        // 检查邮箱是否已存在
        if (isEmailExists(user.getEmail())) {
            return false;
        }

        // 密码加密
        String encryptedPassword = SecurityUtil.sha256(user.getPassword());
        user.setPassword(encryptedPassword);

        // 插入用户
        return userMapper.insert(user) > 0;
    }

    @Override
    public User login(String username, String password) {
        // 根据用户名查询用户
        User user = userMapper.findByUsername(username);
        if (user == null) {
            return null;
        }

        // 验证密码（加密后比较）
        String encryptedPassword = SecurityUtil.sha256(password);
        if (encryptedPassword.equals(user.getPassword())) {
            // 更新最后登录时间
            userMapper.updateLastLoginTime(user.getUserId());
            return user;
        }

        return null;
    }

    @Override
    public boolean isUsernameExists(String username) {
        return userMapper.findByUsername(username) != null;
    }

    @Override
    public boolean isEmailExists(String email) {
        return userMapper.findByEmail(email) != null;
    }
}