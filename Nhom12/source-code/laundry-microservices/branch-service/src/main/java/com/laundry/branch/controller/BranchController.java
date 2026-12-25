package com.laundry.branch.controller;

import com.laundry.branch.domain.Branch;
import com.laundry.branch.domain.Material;
import com.laundry.branch.domain.StockVoucher;
import com.laundry.branch.service.BranchService;
import com.laundry.branch.service.InventoryService;
import com.laundry.common.security.CurrentUser;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/** REST API của branch-service: chi nhánh (/api/branches) và kho vật tư và phiếu nhập/xuất kho (/api/inventory). */
@RestController
public class BranchController {
    private final BranchService branches;
    private final InventoryService inventory;

    public BranchController(BranchService branches, InventoryService inventory) {
        this.branches = branches;
        this.inventory = inventory;
    }

    public record BranchRequest(String name, String address, String phone) {}

    public record MaterialRequest(String name, String unit) {}

    public record VoucherRequest(StockVoucher.Type type, String note, List<InventoryService.LineInput> lines) {}

    // ----- Chi nhánh -----
    @GetMapping("/api/branches")
    public List<Branch> allBranches() {
        return branches.all();
    }

    @GetMapping("/api/branches/{id}")
    public Branch branch(@PathVariable String id) {
        return branches.get(id);
    }

    @PostMapping("/api/branches")
    @ResponseStatus(HttpStatus.CREATED)
    public Branch addBranch(CurrentUser actor, @RequestBody BranchRequest req) {
        return branches.add(actor, req.name(), req.address(), req.phone());
    }

    @PutMapping("/api/branches/{id}/active")
    public Branch setActive(CurrentUser actor, @PathVariable String id, @RequestParam boolean value) {
        return branches.setActive(actor, id, value);
    }

    // ----- Kho vật tư -----
    @GetMapping("/api/inventory/materials")
    public List<Material> materials() {
        return inventory.materials();
    }

    @PostMapping("/api/inventory/materials")
    @ResponseStatus(HttpStatus.CREATED)
    public Material addMaterial(CurrentUser actor, @RequestBody MaterialRequest req) {
        return inventory.addMaterial(actor, req.name(), req.unit());
    }

    @GetMapping("/api/inventory/{branchId}")
    public List<InventoryService.StockView> stock(CurrentUser actor, @PathVariable String branchId) {
        return inventory.stockOf(actor, branchId);
    }

    // ----- Phiếu nhập/xuất kho: cách duy nhất để thay đổi số tồn -----
    @PostMapping("/api/inventory/{branchId}/vouchers")
    @ResponseStatus(HttpStatus.CREATED)
    public StockVoucher createVoucher(CurrentUser actor, @PathVariable String branchId, @RequestBody VoucherRequest req) {
        return inventory.createVoucher(actor, branchId, req.type(), req.note(), req.lines());
    }

    /** Lịch sử phiếu, mới nhất trước. Lọc tùy chọn: ?type=IN|OUT&materialId=VT001 */
    @GetMapping("/api/inventory/{branchId}/vouchers")
    public List<StockVoucher> vouchers(CurrentUser actor, @PathVariable String branchId,
                                       @RequestParam(required = false) StockVoucher.Type type,
                                       @RequestParam(required = false) String materialId) {
        return inventory.vouchers(actor, branchId, type, materialId);
    }

    @GetMapping("/api/inventory/{branchId}/vouchers/{voucherId}")
    public StockVoucher voucher(CurrentUser actor, @PathVariable String branchId, @PathVariable String voucherId) {
        return inventory.voucher(actor, branchId, voucherId);
    }
}
