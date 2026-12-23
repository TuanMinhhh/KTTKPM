package com.laundry.branch;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.laundry.branch.domain.Material;
import com.laundry.branch.repository.BranchRepository;
import com.laundry.branch.repository.InventoryRepository;
import com.laundry.branch.service.BranchService;
import com.laundry.branch.service.InventoryService;
import com.laundry.common.BusinessException;
import com.laundry.common.db.Db;
import com.laundry.common.security.AuthorizationService;
import com.laundry.common.security.CurrentUser;
import com.laundry.common.security.Role;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class BranchServiceTest {
    private final AuthorizationService auth = new AuthorizationService();
    private final Db db = Db.memory();   // CSDL SQLite trong bộ nhớ, sạch cho mỗi test
    private final BranchService branches = new BranchService(new BranchRepository(db), auth);
    private final InventoryService inventory = new InventoryService(new InventoryRepository(db), auth, branches);
    private final CurrentUser warehouse = CurrentUser.of("NV005", Role.WAREHOUSE);

    @Test
    @DisplayName("TC28 - QĐ05: nhập 20, xuất 15 lít nước giặt → tồn 5, cảnh báo; xuất 100 bị từ chối")
    void tc28_inventory() {
        String b = branches.add(CurrentUser.SYSTEM, "CN Cầu Giấy", "x", "y").id();
        Material detergent = inventory.addMaterial(warehouse, "Nước giặt", "lít");
        inventory.receive(warehouse, b, detergent.id(), 20);
        inventory.issue(warehouse, b, detergent.id(), 15);
        assertEquals(5, inventory.quantityOf(b, detergent.id()));
        assertEquals(1, inventory.lowStock(b).size());
        assertThrows(BusinessException.class, () -> inventory.issue(warehouse, b, detergent.id(), 100));
    }

    @Test
    @DisplayName("TC11 (phía chi nhánh) - QĐ04: ngừng hoạt động chi nhánh")
    void tc11_deactivateBranch() {
        String b = branches.add(CurrentUser.SYSTEM, "CN Cầu Giấy", "x", "y").id();
        branches.setActive(CurrentUser.SYSTEM, b, false);
        assertFalse(branches.get(b).active());
    }
}
