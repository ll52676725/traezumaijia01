package com.zumaiji;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("com.zumaiji.mapper")
public class ZumaijiApplication {

    public static void main(String[] args) {
        SpringApplication.run(ZumaijiApplication.class, args);
    }
}
