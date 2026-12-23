package com.laundry.catalog;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/** catalog-service (M01) – cổng 8083: dịch vụ, gói dịch vụ, bảng giá. Mẫu: Composite, Strategy, Prototype. */
@SpringBootApplication(scanBasePackages = "com.laundry")
public class CatalogServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(CatalogServiceApplication.class, args);
    }
}
