package com.laundry.discovery;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.netflix.eureka.server.EnableEurekaServer;

/**
 * Service Discovery (Eureka Server) – cổng 8761.
 * Mỗi microservice khi khởi động sẽ đăng ký tên + địa chỉ vào đây; API Gateway và các service
 * khác tra cứu theo TÊN (ví dụ "catalog-service") thay vì ghi cứng địa chỉ IP/cổng.
 * Bảng điều khiển: http://localhost:8761
 */
@SpringBootApplication
@EnableEurekaServer
public class DiscoveryServerApplication {
    public static void main(String[] args) {
        SpringApplication.run(DiscoveryServerApplication.class, args);
    }
}
