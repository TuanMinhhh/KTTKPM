package com.laundry.staff.config;

import com.laundry.common.IdGenerator;
import com.laundry.common.security.CurrentUser;
import com.laundry.common.security.Role;
import com.laundry.staff.domain.Employee;
import com.laundry.staff.repository.EmployeeRepository;
import com.laundry.staff.service.StaffService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

/** Dữ liệu mẫu (giống DemoData của bản cũ). Mật khẩu demo của mọi tài khoản: 123456. */
@Component
public class DataSeeder implements CommandLineRunner {
    private final StaffService staff;
    private final EmployeeRepository repo;

    public DataSeeder(StaffService staff, EmployeeRepository repo) {
        this.staff = staff;
        this.repo = repo;
    }

    @Override
    public void run(String... args) {
        if (!repo.findAll().isEmpty()) {
            return;
        }
        // Quản trị viên đầu tiên được tạo trực tiếp (chưa có ai để cấp quyền)
        repo.save(new Employee(IdGenerator.next("NV"), "Nguyễn Quản Trị", Role.ADMIN, "CN001", "admin", "123456"));
        CurrentUser admin = CurrentUser.SYSTEM;
        staff.register(admin, "Trần Thị Lễ Tân", Role.RECEPTION, "CN001", "letan", "123456");
        staff.register(admin, "Lê Văn Xử Lý", Role.PROCESSOR, "CN001", "xuly", "123456");
        staff.register(admin, "Phạm Văn Giao Nhận", Role.COURIER, "CN001", "giaonhan", "123456");
        staff.register(admin, "Hoàng Thị Kho", Role.WAREHOUSE, "CN001", "kho", "123456");
    }
}
