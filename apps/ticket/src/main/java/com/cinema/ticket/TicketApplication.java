package com.cinema.ticket;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.transaction.annotation.EnableTransactionManagement;

/**
 * 选座/出票服务 (Seata AT)
 * Port: 8088
 */
@SpringBootApplication(scanBasePackages = {"com.cinema.ticket", "com.cinema.common"})
@EnableDiscoveryClient
@EnableFeignClients(basePackages = "com.cinema")
@EnableTransactionManagement
@MapperScan("com.cinema.ticket.mapper")
public class TicketApplication {
    public static void main(String[] args) {
        SpringApplication.run(TicketApplication.class, args);
    }
}
