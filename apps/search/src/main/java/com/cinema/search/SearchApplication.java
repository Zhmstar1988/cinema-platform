package com.cinema.search;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.transaction.annotation.EnableTransactionManagement;

/**
 * 搜索服务 (ES8 + IK + Redis ZSet热词)
 * Port: 8089
 */
@SpringBootApplication(scanBasePackages = {"com.cinema.search", "com.cinema.common"})
@EnableDiscoveryClient
@EnableFeignClients(basePackages = "com.cinema")
@EnableTransactionManagement
@MapperScan("com.cinema.search.mapper")
public class SearchApplication {
    public static void main(String[] args) {
        SpringApplication.run(SearchApplication.class, args);
    }
}
