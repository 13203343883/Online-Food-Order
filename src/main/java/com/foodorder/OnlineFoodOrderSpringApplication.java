package com.foodorder;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("com.foodorder.mapper")
public class OnlineFoodOrderSpringApplication {

    public static void main(String[] args) {
        SpringApplication.run(OnlineFoodOrderSpringApplication.class, args);
    }

}
