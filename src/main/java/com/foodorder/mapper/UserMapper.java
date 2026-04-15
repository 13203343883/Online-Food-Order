package com.foodorder.mapper;

import com.foodorder.entity.User;
import org.apache.ibatis.annotations.*;

@Mapper
public interface UserMapper {
    // 根据用户名查询用户
    @Select("SELECT * FROM users WHERE username = #{username}")
    User findByUsername(String username);

    // 根据邮箱查询用户
    @Select("SELECT * FROM users WHERE email = #{email}")
    User findByEmail(String email);

    // 插入用户
    @Insert("INSERT INTO users (username, password, email, phone) " +
            "VALUES (#{username}, #{password}, #{email}, #{phone})")
    @Options(useGeneratedKeys = true, keyProperty = "userId")
    int insert(User user);

    // 更新用户最后登录时间
    @Update("UPDATE users SET last_login_time = NOW() WHERE user_id = #{userId}")
    int updateLastLoginTime(Integer userId);
}