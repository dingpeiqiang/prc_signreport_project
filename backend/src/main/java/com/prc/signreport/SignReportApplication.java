package com.prc.signreport;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 资费备案助手 - 主启动类
 * Tariff Filing Assistant Main Application
 */
@SpringBootApplication
@MapperScan("com.prc.signreport.mapper")
public class SignReportApplication {

    public static void main(String[] args) {
        SpringApplication.run(SignReportApplication.class, args);
    }
}
