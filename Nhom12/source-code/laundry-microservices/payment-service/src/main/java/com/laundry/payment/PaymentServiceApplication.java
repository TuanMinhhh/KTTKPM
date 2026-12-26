package com.laundry.payment;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/** payment-service (M06) – cổng 8086: thanh toán. Mẫu: Factory Method (phương thức thanh toán), Adapter (ngân hàng xác nhận chuyển khoản). */
@SpringBootApplication(scanBasePackages = "com.laundry")
public class PaymentServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(PaymentServiceApplication.class, args);
    }
}
