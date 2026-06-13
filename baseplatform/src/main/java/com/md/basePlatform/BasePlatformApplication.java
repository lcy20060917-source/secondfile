package com.md.baseplatform;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Spring Boot 启动入口，扫描 MyBatis Mapper 接口。
 */
@SpringBootApplication
@MapperScan("com.md.baseplatform.mapper")
public class BasePlatformApplication {

    public static void main(String[] args) {
        SpringApplication.run(BasePlatformApplication.class, args);
    }
}
