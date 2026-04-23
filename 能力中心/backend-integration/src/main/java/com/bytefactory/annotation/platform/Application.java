package com.bytefactory.annotation.platform;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 标注平台应用程序启动类
 * 
 * @author ByteFactory
 * @version 1.0.0
 */
@SpringBootApplication
@MapperScan("com.bytefactory.annotation.platform.mapper")
public class Application {

    public static void main(String[] args) {
        SpringApplication.run(Application.class, args);
    }
}