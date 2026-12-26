package com.laundry.branch.service;

import com.laundry.branch.domain.Branch;
import com.laundry.branch.repository.BranchRepository;
import com.laundry.common.AccessDeniedException;
import com.laundry.common.BusinessException;
import com.laundry.common.IdGenerator;
import com.laundry.common.NotFoundException;
import com.laundry.common.security.AccessLevel;
import com.laundry.common.security.AuthorizationService;
import com.laundry.common.security.CurrentUser;
import com.laundry.common.security.ModuleId;
import com.laundry.common.security.Role;
import java.util.List;
import org.springframework.stereotype.Service;

/** M09 (phần chi nhánh): thêm, sửa, xem thông tin chi nhánh. */
@Service
public class BranchService {
    private final BranchRepository repo;
    private final AuthorizationService auth;

    public BranchService(BranchRepository repo, AuthorizationService auth) {
        this.repo = repo;
        this.auth = auth;
    }

    public Branch add(CurrentUser actor, String name, String address, String phone) {
        requireAdmin(actor);
        if (name == null || name.isBlank()) {
            throw new BusinessException("Tên chi nhánh là bắt buộc.");
        }
        return repo.save(new Branch(IdGenerator.next("CN"), name.trim(), address, phone, true));
    }

    public Branch setActive(CurrentUser actor, String branchId, boolean active) {
        requireAdmin(actor);
        return repo.save(get(branchId).withActive(active));
    }

    /**
     * M09 gộp chi nhánh và kho: NV kho có quyền thao tác M09 để lập phiếu kho,
     * nhưng thêm hoặc khóa chi nhánh chỉ dành cho quản trị viên (UC12).
     */
    private void requireAdmin(CurrentUser actor) {
        auth.require(actor, ModuleId.M09, AccessLevel.MANAGE);
        if (actor.role() != Role.ADMIN) {
            throw new AccessDeniedException("Chỉ quản trị viên được thêm hoặc khóa chi nhánh.");
        }
    }

    /** Được order-service gọi khi tạo đơn để kiểm tra chi nhánh còn hoạt động (QĐ04). */
    public Branch get(String id) {
        return repo.findById(id).orElseThrow(() -> new NotFoundException("Không tìm thấy chi nhánh " + id));
    }

    public List<Branch> all() {
        return repo.findAll();
    }
}
