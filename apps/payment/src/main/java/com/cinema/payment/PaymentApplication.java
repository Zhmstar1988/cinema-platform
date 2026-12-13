package com.cinema.payment;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.transaction.annotation.EnableTransactionManagement;

/**
 * 支付服务 (RSA2 Alipay/Wechat + Seata AT)
 * Port: 8087
 */
@SpringBootApplication(scanBasePackages = {"com.cinema.payment", "com.cinema.common"})
@EnableDiscoveryClient
@EnableFeignClients(basePackages = "com.cinema")
@EnableTransactionManagement
@MapperScan("com.cinema.payment.mapper")
public class PaymentApplication {
    public static void main(String[] args) {
        SpringApplication.run(PaymentApplication.class, args);
    }
}
