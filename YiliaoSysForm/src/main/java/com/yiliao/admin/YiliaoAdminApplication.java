package com.yiliao.admin;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("com.yiliao.admin.mapper")
public class YiliaoAdminApplication {

    public static void main(String[] args) {
        SpringApplication.run(YiliaoAdminApplication.class, args);
    }

}
