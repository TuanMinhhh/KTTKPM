package com.laundry.business.staff;

import com.laundry.common.BusinessException;
import com.laundry.common.IdGenerator;
import java.util.List;

/** Module M08: quản lý nhân viên, tài khoản, vai trò. */
public class StaffService implements StaffApi {
    private final EmployeeRepository repo;
    private final AuthorizationService auth;

    public StaffService(EmployeeRepository repo, AuthorizationService auth) {
        this.repo = repo;
        this.auth = auth;
    }

    /** Tạo quản trị viên đầu tiên khi khởi tạo hệ thống (chưa có ai để cấp quyền). */
    public Employee bootstrapAdmin(String name, String branchId) {
        return repo.save(new Employee(IdGenerator.next("NV"), name, Role.ADMIN, branchId));
    }

    public Employee register(Employee actor, String name, Role role, String branchId) {
        auth.require(actor, ModuleId.M08, AccessLevel.MANAGE);
        if (name == null || name.isBlank()) {
            throw new BusinessException("Tên nhân viên không được để trống.");
        }
        return repo.save(new Employee(IdGenerator.next("NV"), name.trim(), role, branchId));
    }

    @Override
    public Employee get(String id) {
        return repo.findById(id).orElseThrow(() -> new BusinessException("Không tìm thấy nhân viên " + id));
    }

    public List<Employee> all() {
        return repo.findAll();
    }
}
