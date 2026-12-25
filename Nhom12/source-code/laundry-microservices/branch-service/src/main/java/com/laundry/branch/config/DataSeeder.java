package com.laundry.branch.config;

import com.laundry.branch.domain.Material;
import com.laundry.branch.domain.StockVoucher;
import com.laundry.branch.repository.BranchRepository;
import com.laundry.branch.service.BranchService;
import com.laundry.branch.service.InventoryService;
import com.laundry.branch.service.InventoryService.LineInput;
import com.laundry.common.security.CurrentUser;
import java.util.List;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

/** Dữ liệu mẫu: 2 chi nhánh (CN001, CN002), 5 loại vật tư và 3 phiếu nhập/xuất kho. */
@Component
public class DataSeeder implements CommandLineRunner {
    private final BranchService branches;
    private final BranchRepository repo;
    private final InventoryService inventory;

    public DataSeeder(BranchService branches, BranchRepository repo, InventoryService inventory) {
        this.branches = branches;
        this.repo = repo;
        this.inventory = inventory;
    }

    @Override
    public void run(String... args) {
        if (!repo.findAll().isEmpty()) {
            return;
        }
        CurrentUser admin = CurrentUser.SYSTEM;
        String b1 = branches.add(admin, "Chi nhánh Cầu Giấy", "100 Cầu Giấy, Hà Nội", "02411112222").id();
        String b2 = branches.add(admin, "Chi nhánh Thanh Xuân", "25 Nguyễn Trãi, Hà Nội", "02433334444").id();

        Material detergent = inventory.addMaterial(admin, "Nước giặt", "lít");
        Material powder = inventory.addMaterial(admin, "Bột giặt", "kg");
        Material softener = inventory.addMaterial(admin, "Nước xả", "lít");
        Material bag = inventory.addMaterial(admin, "Túi đựng đồ", "cái");
        Material hanger = inventory.addMaterial(admin, "Móc treo", "cái");

        // Tồn kho được tạo qua phiếu nhập/xuất như nghiệp vụ thật, để tab Kho có sẵn lịch sử phiếu.
        // Tồn cuối: CN001 nước giặt 40, bột giặt 25, nước xả 8 (dưới ngưỡng), túi 200, móc 150; CN002 nước giặt 15, bột giặt 5 (dưới ngưỡng).
        inventory.createVoucher(admin, b1, StockVoucher.Type.IN, "Tồn đầu kỳ", List.of(
            new LineInput(detergent.id(), 50), new LineInput(powder.id(), 25), new LineInput(softener.id(), 8),
            new LineInput(bag.id(), 200), new LineInput(hanger.id(), 150)));
        inventory.createVoucher(admin, b1, StockVoucher.Type.OUT, "Xuất dùng cho ca sáng", List.of(
            new LineInput(detergent.id(), 10)));
        inventory.createVoucher(admin, b2, StockVoucher.Type.IN, "Tồn đầu kỳ", List.of(
            new LineInput(detergent.id(), 15), new LineInput(powder.id(), 5)));
    }
}
