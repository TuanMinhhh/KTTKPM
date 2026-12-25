package com.laundry.branch;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/** branch-service (M09) – cổng 8082: chi nhánh, kho vật tư và phiếu nhập/xuất kho theo chi nhánh. */
@SpringBootApplication(scanBasePackages = "com.laundry")
public class BranchServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(BranchServiceApplication.class, args);
    }
}
