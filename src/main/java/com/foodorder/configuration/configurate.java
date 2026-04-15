package com.foodorder.configuration; // 根据你的包名修改

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class configurate {

    @Bean
    public WebMvcConfigurer corsConfigurer() {
        return new WebMvcConfigurer() {
            @Override
            public void addCorsMappings(CorsRegistry registry) {
                registry.addMapping("/**")  // 所有路径
                        .allowedOrigins("http://localhost:3000") // 前端地址
                        .allowedMethods("*")  // 所有方法
                        .allowedHeaders("*")  // 所有头部
                        .allowCredentials(true); // 允许凭证
            }
        };
    }
}