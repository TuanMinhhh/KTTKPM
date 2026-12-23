package com.laundry.staff.controller;

import com.laundry.common.security.CurrentUser;
import com.laundry.common.security.Role;
import com.laundry.staff.domain.Employee;
import com.laundry.staff.service.StaffService;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/** REST API của staff-service. */
@RestController
public class StaffController {
    private final StaffService staff;

    public StaffController(StaffService staff) {
        this.staff = staff;
    }

    public record LoginRequest(String username, String password) {}

    public record RegisterRequest(String name, Role role, String branchId, String username, String password) {}

    @PostMapping("/api/auth/login")
    public Employee login(@RequestBody LoginRequest req) {
        return staff.login(req.username(), req.password());
    }

    @GetMapping("/api/staff")
    public List<Employee> all() {
        return staff.all();
    }

    /** Được processing-service gọi để kiểm tra vai trò nhân viên giao nhận khi phân công. */
    @GetMapping("/api/staff/{id}")
    public Employee get(@PathVariable String id) {
        return staff.get(id);
    }

    @PostMapping("/api/staff")
    @ResponseStatus(HttpStatus.CREATED)
    public Employee register(CurrentUser actor, @RequestBody RegisterRequest req) {
        return staff.register(actor, req.name(), req.role(), req.branchId(), req.username(), req.password());
    }
}
