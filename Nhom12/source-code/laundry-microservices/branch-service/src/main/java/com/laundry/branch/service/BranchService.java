package com.laundry.branch.service;

import com.laundry.branch.domain.Branch;
import com.laundry.branch.repository.BranchRepository;
import com.laundry.common.BusinessException;
import com.laundry.common.IdGenerator;
import com.laundry.common.NotFoundException;
import com.laundry.common.security.AccessLevel;
import com.laundry.common.security.AuthorizationService;
import com.laundry.common.security.CurrentUser;
import com.laundry.common.security.ModuleId;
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
        auth.require(actor, ModuleId.M09, AccessLevel.MANAGE);
        if (name == null || name.isBlank()) {
            throw new BusinessException("Tên chi nhánh là bắt buộc.");
        }
        return repo.save(new Branch(IdGenerator.next("CN"), name.trim(), address, phone, true));
    }

    public Branch setActive(CurrentUser actor, String branchId, boolean active) {
        auth.require(actor, ModuleId.M09, AccessLevel.MANAGE);
        return repo.save(get(branchId).withActive(active));
    }

    /** Được order-service gọi khi tạo đơn để kiểm tra chi nhánh còn hoạt động (QĐ04). */
    public Branch get(String id) {
        return repo.findById(id).orElseThrow(() -> new NotFoundException("Không tìm thấy chi nhánh " + id));
    }

    public List<Branch> all() {
        return repo.findAll();
    }
}
