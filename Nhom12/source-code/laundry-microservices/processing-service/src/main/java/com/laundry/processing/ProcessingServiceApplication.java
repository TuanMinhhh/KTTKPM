package com.laundry.processing;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

/**
 * processing-service – cổng 8085: xử lý đơn (M04) và giao nhận + GPS (M05).
 * Mẫu: State (trạng thái xử lý), Observer (báo cho notification-service khi đổi trạng thái), Adapter (GPS giả lập).
 * Gọi tới: staff-service (kiểm tra nhân viên giao nhận), notification-service (gửi thông báo).
 */
@SpringBootApplication(scanBasePackages = "com.laundry")
@EnableFeignClients
public class ProcessingServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(ProcessingServiceApplication.class, args);
    }
}
