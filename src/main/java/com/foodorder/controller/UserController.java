package com.foodorder.controller;

import com.foodorder.entity.User;
import com.foodorder.service.UserService;
import com.foodorder.util.SecurityUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpSession;  // Spring Boot 3.x 使用 jakarta.servlet
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "http://localhost:8081") // 允许Vue前端访问
public class UserController {

    private final UserService userService;

    // 使用构造器注入（推荐）
    @Autowired
    public UserController(UserService userService) {
        this.userService = userService;
    }

    // 注册接口
    @PostMapping("/register")
    public ResponseEntity<Map<String, Object>> register(@RequestBody User user) {
        Map<String, Object> response = new HashMap<>();

        boolean success = userService.register(user);
        if (success) {
            response.put("success", true);
            response.put("message", "注册成功");
        } else {
            response.put("success", false);
            response.put("message", "用户名或邮箱已存在");
        }

        return ResponseEntity.ok(response);
    }

    // 登录接口
    @PostMapping("/login")
    public ResponseEntity<Map<String, Object>> login(@RequestBody Map<String, String> loginData,
                                                     HttpSession session) {
        String username = loginData.get("username");
        String password = loginData.get("password");

        Map<String, Object> response = new HashMap<>();
        User user = userService.login(username, password);

        if (user != null) {
            // 登录成功，将用户信息存入session（敏感信息不要存）
            session.setAttribute("userId", user.getUserId());
            session.setAttribute("username", user.getUsername());

            response.put("success", true);
            response.put("message", "登录成功");

            // 创建一个安全的用户对象返回（不包含密码）
            Map<String, Object> safeUser = new HashMap<>();
            safeUser.put("userId", user.getUserId());
            safeUser.put("username", user.getUsername());
            safeUser.put("email", user.getEmail());
            safeUser.put("phone", user.getPhone());
            safeUser.put("createTime", user.getCreateTime());
            response.put("user", safeUser);
        } else {
            response.put("success", false);
            response.put("message", "用户名或密码错误");
        }

        return ResponseEntity.ok(response);
    }

    // 检查用户名是否可用
    @GetMapping("/check-username")
    public ResponseEntity<Map<String, Object>> checkUsername(@RequestParam String username) {
        Map<String, Object> response = new HashMap<>();
        boolean exists = userService.isUsernameExists(username);
        response.put("exists", exists);
        response.put("message", exists ? "用户名已存在" : "用户名可用");
        return ResponseEntity.ok(response);
    }

    // 检查邮箱是否可用
    @GetMapping("/check-email")
    public ResponseEntity<Map<String, Object>> checkEmail(@RequestParam String email) {
        Map<String, Object> response = new HashMap<>();
        boolean exists = userService.isEmailExists(email);
        response.put("exists", exists);
        response.put("message", exists ? "邮箱已被注册" : "邮箱可用");
        return ResponseEntity.ok(response);
    }

    // 获取验证码（简化版，实际应该生成图片）
    @GetMapping("/captcha")
    public ResponseEntity<Map<String, Object>> getCaptcha(HttpSession session) {
        String captcha = SecurityUtil.generateCaptcha(4);
        session.setAttribute("captcha", captcha);

        Map<String, Object> response = new HashMap<>();
        response.put("captcha", captcha);
        return ResponseEntity.ok(response);
    }

    // 退出登录
    @PostMapping("/logout")
    public ResponseEntity<Map<String, Object>> logout(HttpSession session) {
        session.invalidate();  // 使session失效

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", "退出成功");
        return ResponseEntity.ok(response);
    }

    // 获取当前用户信息
    @GetMapping("/current-user")
    public ResponseEntity<Map<String, Object>> getCurrentUser(HttpSession session) {
        Map<String, Object> response = new HashMap<>();
        String username = (String) session.getAttribute("username");
        Integer userId = (Integer) session.getAttribute("userId");

        if (username != null && userId != null) {
            response.put("loggedIn", true);
            response.put("username", username);
            response.put("userId", userId);
        } else {
            response.put("loggedIn", false);
        }

        return ResponseEntity.ok(response);
    }

    // 验证验证码（用于登录时）
    @PostMapping("/verify-captcha")
    public ResponseEntity<Map<String, Object>> verifyCaptcha(@RequestBody Map<String, String> captchaData,
                                                             HttpSession session) {
        String inputCaptcha = captchaData.get("captcha");
        String sessionCaptcha = (String) session.getAttribute("captcha");

        Map<String, Object> response = new HashMap<>();

        if (sessionCaptcha != null && sessionCaptcha.equalsIgnoreCase(inputCaptcha)) {
            response.put("valid", true);
            response.put("message", "验证码正确");
            session.removeAttribute("captcha");  // 验证成功后移除
        } else {
            response.put("valid", false);
            response.put("message", "验证码错误");
        }

        return ResponseEntity.ok(response);
    }



}