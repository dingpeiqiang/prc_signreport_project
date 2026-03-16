package com.prc.signreport;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * 资费备案助手 - 主应用程序类
 * Tariff Filing Assistant - Main Application
 *
 * @author PRC
 */
@SpringBootApplication
@MapperScan("com.prc.signreport.mapper")
@EnableScheduling
public class SignReportApplication {

    public static void main(String[] args) {
        SpringApplication.run(SignReportApplication.class, args);
    }
}
