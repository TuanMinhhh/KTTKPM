package com.laundry.staff;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/** staff-service (M08) – cổng 8081: nhân viên, tài khoản, đăng nhập. */
@SpringBootApplication(scanBasePackages = "com.laundry")
public class StaffServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(StaffServiceApplication.class, args);
    }
}
