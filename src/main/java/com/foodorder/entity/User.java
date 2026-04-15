package com.foodorder.entity;

import lombok.Data;
import java.util.Date;

@Data
public class User {
    private Integer userId;
    private String username;
    private String password;
    private String email;
    private String phone;
    private Date createTime;
    private Date lastLoginTime;
    private Boolean isActive;

    // 无参构造函数
    public User() {}

    // 带参构造函数
    public User(String username, String password, String email) {
        this.username = username;
        this.password = password;
        this.email = email;
    }
}
