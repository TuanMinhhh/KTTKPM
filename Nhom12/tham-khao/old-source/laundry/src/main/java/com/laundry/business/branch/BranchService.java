package com.laundry.business.branch;

import com.laundry.business.staff.AccessLevel;
import com.laundry.business.staff.AuthorizationService;
import com.laundry.business.staff.Employee;
import com.laundry.business.staff.ModuleId;
import com.laundry.common.BusinessException;
import com.laundry.common.IdGenerator;
import java.util.List;

/** Module M09 (phần chi nhánh): thêm, sửa, xem thông tin chi nhánh. */
public class BranchService implements BranchApi {
    private final BranchRepository repo;
    private final AuthorizationService auth;

    public BranchService(BranchRepository repo, AuthorizationService auth) {
        this.repo = repo;
        this.auth = auth;
    }

    public Branch add(Employee actor, String name, String address, String phone) {
        auth.require(actor, ModuleId.M09, AccessLevel.MANAGE);
        return repo.save(new Branch(IdGenerator.next("CN"), name, address, phone, true));
    }

    public Branch setActive(Employee actor, String branchId, boolean active) {
        auth.require(actor, ModuleId.M09, AccessLevel.MANAGE);
        return repo.save(get(branchId).withActive(active));
    }

    @Override
    public Branch get(String id) {
        return repo.findById(id).orElseThrow(() -> new BusinessException("Không tìm thấy chi nhánh " + id));
    }

    @Override
    public List<Branch> all() {
        return repo.findAll();
    }
}
