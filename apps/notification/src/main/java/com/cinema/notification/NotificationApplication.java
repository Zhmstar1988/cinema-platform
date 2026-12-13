package com.cinema.notification;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.transaction.annotation.EnableTransactionManagement;

/**
 * 通知服务 (SMS/Email/WebSocket/企业微信 + DLQ)
 * Port: 8090
 */
@SpringBootApplication(scanBasePackages = {"com.cinema.notification", "com.cinema.common"})
@EnableDiscoveryClient
@EnableFeignClients(basePackages = "com.cinema")
@EnableTransactionManagement
@MapperScan("com.cinema.notification.mapper")
public class NotificationApplication {
    public static void main(String[] args) {
        SpringApplication.run(NotificationApplication.class, args);
    }
}
