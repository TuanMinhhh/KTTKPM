package com.laundry.notification;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/** notification-service (M07) – cổng 8087: gửi thông báo cho khách. Mẫu: Adapter (SMS), Singleton (SystemConfig). */
@SpringBootApplication(scanBasePackages = "com.laundry")
public class NotificationServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(NotificationServiceApplication.class, args);
    }
}
