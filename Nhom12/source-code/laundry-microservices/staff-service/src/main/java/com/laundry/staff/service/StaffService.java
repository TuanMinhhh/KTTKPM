package com.laundry.staff.service;

import com.laundry.common.BusinessException;
import com.laundry.common.IdGenerator;
import com.laundry.common.NotFoundException;
import com.laundry.common.UnauthenticatedException;
import com.laundry.common.security.AccessLevel;
import com.laundry.common.security.AuthorizationService;
import com.laundry.common.security.CurrentUser;
import com.laundry.common.security.ModuleId;
import com.laundry.common.security.Role;
import com.laundry.staff.domain.Employee;
import com.laundry.staff.repository.EmployeeRepository;
import java.util.List;
import org.springframework.stereotype.Service;

/** M08: quản lý nhân viên, tài khoản và đăng nhập. */
@Service
public class StaffService {
    private final EmployeeRepository repo;
    private final AuthorizationService auth;

    public StaffService(EmployeeRepository repo, AuthorizationService auth) {
        this.repo = repo;
        this.auth = auth;
    }

    public synchronized Employee register(CurrentUser actor, String name, Role role, String branchId, String username, String password) {
        auth.require(actor, ModuleId.M08, AccessLevel.MANAGE);
        if (name == null || name.isBlank() || role == null) {
            throw new BusinessException("Tên và vai trò nhân viên là bắt buộc.");
        }
        if (username == null || username.isBlank() || password == null || password.isBlank()) {
            throw new BusinessException("Tên đăng nhập và mật khẩu là bắt buộc.");
        }
        String user = username.trim();
        if (repo.findByUsername(user).isPresent()) {
            throw new BusinessException("Tên đăng nhập " + user + " đã tồn tại.");
        }
        return repo.save(new Employee(IdGenerator.next("NV"), name.trim(), role, branchId, user, password));
    }

    /** Đăng nhập: trả về thông tin nhân viên để giao diện gửi kèm trong các yêu cầu sau. */
    public Employee login(String username, String password) {
        Employee e = repo.findByUsername(username == null ? "" : username.trim())
            .orElseThrow(() -> new UnauthenticatedException("Sai tên đăng nhập hoặc mật khẩu."));
        if (!e.password().equals(password)) {
            throw new UnauthenticatedException("Sai tên đăng nhập hoặc mật khẩu.");
        }
        return e;
    }

    public Employee get(String id) {
        return repo.findById(id).orElseThrow(() -> new NotFoundException("Không tìm thấy nhân viên " + id));
    }

    public List<Employee> all() {
        return repo.findAll();
    }
}
