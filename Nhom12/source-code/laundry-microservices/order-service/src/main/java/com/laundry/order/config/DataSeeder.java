package com.laundry.order.config;

import com.laundry.common.IdGenerator;
import com.laundry.order.domain.Customer;
import com.laundry.order.repository.CustomerRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

/** Dữ liệu mẫu: 3 khách hàng (ghi thẳng vào kho dữ liệu, không qua kiểm tra quyền). Đơn hàng được tạo trong lúc demo. */
@Component
public class DataSeeder implements CommandLineRunner {
    private final CustomerRepository repo;

    public DataSeeder(CustomerRepository repo) {
        this.repo = repo;
    }

    @Override
    public void run(String... args) {
        if (!repo.findAll().isEmpty()) {
            return;
        }
        repo.save(new Customer(IdGenerator.next("KH"), "Nguyễn Văn An", "0901234567", "12 Cầu Giấy, Hà Nội"));
        repo.save(new Customer(IdGenerator.next("KH"), "Trần Thị Bình", "0912345678", "45 Xuân Thủy, Hà Nội"));
        repo.save(new Customer(IdGenerator.next("KH"), "Lê Minh Châu", "0987654321", "8 Nguyễn Trãi, Hà Nội"));
    }
}
