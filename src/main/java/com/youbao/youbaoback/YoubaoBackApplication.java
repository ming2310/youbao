package com.youbao.youbaoback;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import javax.annotation.ManagedBean;

@SpringBootApplication
@MapperScan("com.youbao.youbaoback.mapper")
public class YoubaoBackApplication {

    public static void main(String[] args) {
        SpringApplication.run(YoubaoBackApplication.class, args);
    }

}
