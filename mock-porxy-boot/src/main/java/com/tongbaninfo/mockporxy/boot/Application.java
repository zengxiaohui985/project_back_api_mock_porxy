package com.tongbaninfo.mockporxy.boot;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;

@SpringBootApplication
@ComponentScan(basePackages = "com.tongbaninfo")
@MapperScan(basePackages = "com.tongbaninfo.mockporxy.core.mapper")
public class Application {
    public static void main(String[] args) {
        // kingbase8 连接字符编码
        System.setProperty("file.encoding", "UTF8");
        SpringApplication.run(Application.class, args);
    }
}
