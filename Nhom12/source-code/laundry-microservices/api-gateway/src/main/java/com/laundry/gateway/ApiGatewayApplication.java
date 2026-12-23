package com.laundry.gateway;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * API Gateway – cổng 8080, điểm vào duy nhất của hệ thống.
 *  - Giao diện web: http://localhost:8080
 *  - Mọi yêu cầu /api/** được định tuyến tới service tương ứng theo bảng route trong application.yml.
 *  - Địa chỉ dạng lb://ten-service: Gateway hỏi Eureka để biết service đang chạy ở đâu
 *    và tự cân bằng tải nếu service có nhiều bản chạy.
 */
@SpringBootApplication
public class ApiGatewayApplication {
    public static void main(String[] args) {
        SpringApplication.run(ApiGatewayApplication.class, args);
    }
}
