package com.cinema.movie;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.transaction.annotation.EnableTransactionManagement;

/**
 * 电影/演员/导演/分类/评分 (CQRS+ES)
 * Port: 8084
 */
@SpringBootApplication(scanBasePackages = {"com.cinema.movie", "com.cinema.common"})
@EnableDiscoveryClient
@EnableFeignClients(basePackages = "com.cinema")
@EnableScheduling
@EnableTransactionManagement
@MapperScan("com.cinema.movie.mapper")
public class MovieApplication {
    public static void main(String[] args) {
        SpringApplication.run(MovieApplication.class, args);
    }
}
