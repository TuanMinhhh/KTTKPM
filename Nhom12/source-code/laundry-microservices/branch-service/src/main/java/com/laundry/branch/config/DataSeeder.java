package com.laundry.branch.config;

import com.laundry.branch.domain.Material;
import com.laundry.branch.repository.BranchRepository;
import com.laundry.branch.service.BranchService;
import com.laundry.branch.service.InventoryService;
import com.laundry.common.security.CurrentUser;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

/** Dữ liệu mẫu: 2 chi nhánh (CN001, CN002) và 5 loại vật tư. */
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

        inventory.receive(admin, b1, detergent.id(), 40);
        inventory.receive(admin, b1, powder.id(), 25);
        inventory.receive(admin, b1, softener.id(), 8);
        inventory.receive(admin, b1, bag.id(), 200);
        inventory.receive(admin, b1, hanger.id(), 150);
        inventory.receive(admin, b2, detergent.id(), 15);
        inventory.receive(admin, b2, powder.id(), 5);
    }
}
