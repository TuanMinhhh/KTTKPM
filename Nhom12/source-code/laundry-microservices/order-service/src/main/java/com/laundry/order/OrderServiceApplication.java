package com.laundry.order;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

/**
 * order-service – cổng 8084: khách hàng (M02), đơn hàng (M03), báo cáo (M10).
 * Mẫu: Builder (dựng đơn), Facade (điều phối quy trình đơn qua nhiều service).
 * Gọi tới: catalog-service, branch-service, processing-service, payment-service.
 */
@SpringBootApplication(scanBasePackages = "com.laundry")
@EnableFeignClients
public class OrderServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(OrderServiceApplication.class, args);
    }
}
