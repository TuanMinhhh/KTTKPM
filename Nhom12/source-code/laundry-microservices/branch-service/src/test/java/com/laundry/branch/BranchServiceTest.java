package com.laundry.branch;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.laundry.branch.domain.Material;
import com.laundry.branch.domain.StockVoucher;
import com.laundry.branch.repository.BranchRepository;
import com.laundry.branch.repository.InventoryRepository;
import com.laundry.branch.service.BranchService;
import com.laundry.branch.service.InventoryService;
import com.laundry.branch.service.InventoryService.LineInput;
import com.laundry.common.AccessDeniedException;
import com.laundry.common.BusinessException;
import com.laundry.common.IdGenerator;
import com.laundry.common.NotFoundException;
import com.laundry.common.db.Db;
import com.laundry.common.security.AuthorizationService;
import com.laundry.common.security.CurrentUser;
import com.laundry.common.security.Role;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class BranchServiceTest {
    private static final StockVoucher.Type IN = StockVoucher.Type.IN;
    private static final StockVoucher.Type OUT = StockVoucher.Type.OUT;

    private final AuthorizationService auth = new AuthorizationService();
    private final Db db = Db.memory();   // CSDL SQLite trong bộ nhớ, sạch cho mỗi test
    private final BranchService branches = new BranchService(new BranchRepository(db), auth);
    private final InventoryService inventory = new InventoryService(new InventoryRepository(db), auth, branches);
    private final CurrentUser warehouse = CurrentUser.of("NV005", Role.WAREHOUSE);

    private String b;
    private Material detergent;
    private Material powder;

    @BeforeEach
    void setUp() {
        IdGenerator.reset();
        b = branches.add(CurrentUser.SYSTEM, "CN Cầu Giấy", "x", "y").id();
        detergent = inventory.addMaterial(warehouse, "Nước giặt", "lít");
        powder = inventory.addMaterial(warehouse, "Bột giặt", "kg");
    }

    @Test
    @DisplayName("TC28 - QĐ05: phiếu nhập 20, phiếu xuất 15 lít nước giặt → tồn 5, cảnh báo; phiếu xuất 100 bị từ chối")
    void tc28_inventory() {
        StockVoucher pn = inventory.createVoucher(warehouse, b, IN, "Nhập từ nhà cung cấp", List.of(new LineInput(detergent.id(), 20)));
        StockVoucher px = inventory.createVoucher(warehouse, b, OUT, "Dùng cho ca sáng", List.of(new LineInput(detergent.id(), 15)));
        assertEquals("PN001", pn.id());
        assertEquals("PX001", px.id());
        assertEquals(5, inventory.quantityOf(b, detergent.id()));
        assertEquals(1, inventory.lowStock(b).size());
        assertThrows(BusinessException.class,
            () -> inventory.createVoucher(warehouse, b, OUT, "", List.of(new LineInput(detergent.id(), 100))));
        assertEquals(5, inventory.quantityOf(b, detergent.id()));
    }

    @Test
    @DisplayName("TC43 - Phiếu nhiều dòng ghi trọn vẹn: một dòng xuất vượt tồn thì cả phiếu bị từ chối, không dòng nào bị trừ")
    void tc43_voucherIsAllOrNothing() {
        inventory.createVoucher(warehouse, b, IN, "Tồn đầu kỳ",
            List.of(new LineInput(detergent.id(), 10), new LineInput(powder.id(), 3)));

        BusinessException e = assertThrows(BusinessException.class, () -> inventory.createVoucher(warehouse, b, OUT, "Xuất ca chiều",
            List.of(new LineInput(detergent.id(), 4), new LineInput(powder.id(), 5))));
        assertTrue(e.getMessage().contains("Bột giặt"));

        assertEquals(10, inventory.quantityOf(b, detergent.id()));   // dòng hợp lệ cũng không bị trừ
        assertEquals(3, inventory.quantityOf(b, powder.id()));
        assertEquals(1, inventory.vouchers(warehouse, b, null, null).size());   // chỉ còn phiếu nhập ban đầu
    }

    @Test
    @DisplayName("TC44 - Lịch sử phiếu: mới nhất trước, ghi tồn sau phiếu, người lập; lọc theo loại và vật tư; xem chi tiết")
    void tc44_voucherHistory() {
        inventory.createVoucher(warehouse, b, IN, "Tồn đầu kỳ",
            List.of(new LineInput(detergent.id(), 30), new LineInput(powder.id(), 12)));
        inventory.createVoucher(warehouse, b, OUT, "  Dùng cho ca sáng  ", List.of(new LineInput(detergent.id(), 8)));

        List<StockVoucher> all = inventory.vouchers(warehouse, b, null, null);
        assertEquals(List.of("PX001", "PN001"), all.stream().map(StockVoucher::id).toList());
        StockVoucher px = all.get(0);
        assertEquals("NV005", px.createdBy());
        assertEquals("Dùng cho ca sáng", px.note());
        assertEquals(new StockVoucher.Line(detergent.id(), 8, 22), px.lines().get(0));
        assertEquals(2, all.get(1).lines().size());

        assertEquals(1, inventory.vouchers(warehouse, b, IN, null).size());
        assertEquals(1, inventory.vouchers(warehouse, b, null, powder.id()).size());
        assertEquals(px, inventory.voucher(warehouse, b, "PX001"));
        assertThrows(NotFoundException.class, () -> inventory.voucher(warehouse, b, "PX999"));
    }

    @Test
    @DisplayName("Lập phiếu: NV tiếp nhận không có quyền; thiếu loại, không có dòng, số lượng ≤ 0, vật tư lặp đều bị từ chối")
    void voucherValidation() {
        CurrentUser reception = CurrentUser.of("NV002", Role.RECEPTION);
        List<LineInput> one = List.of(new LineInput(detergent.id(), 1));
        assertThrows(AccessDeniedException.class, () -> inventory.createVoucher(reception, b, IN, "", one));
        assertThrows(AccessDeniedException.class, () -> inventory.vouchers(reception, b, null, null));
        assertThrows(BusinessException.class, () -> inventory.createVoucher(warehouse, b, null, "", one));
        assertThrows(BusinessException.class, () -> inventory.createVoucher(warehouse, b, IN, "", List.of()));
        assertThrows(BusinessException.class,
            () -> inventory.createVoucher(warehouse, b, IN, "", List.of(new LineInput(detergent.id(), 0))));
        assertThrows(BusinessException.class, () -> inventory.createVoucher(warehouse, b, IN, "",
            List.of(new LineInput(detergent.id(), 1), new LineInput(detergent.id(), 2))));
        assertThrows(NotFoundException.class,
            () -> inventory.createVoucher(warehouse, b, IN, "", List.of(new LineInput("VT999", 1))));
        assertEquals(0, inventory.quantityOf(b, detergent.id()));
    }

    @Test
    @DisplayName("TC11 (phía chi nhánh) - QĐ04: ngừng hoạt động chi nhánh; chỉ quản trị viên được khóa/thêm chi nhánh")
    void tc11_deactivateBranch() {
        assertThrows(AccessDeniedException.class, () -> branches.setActive(warehouse, b, false));
        assertThrows(AccessDeniedException.class, () -> branches.add(warehouse, "CN mới", "x", "y"));
        assertTrue(branches.get(b).active());
        branches.setActive(CurrentUser.SYSTEM, b, false);
        assertFalse(branches.get(b).active());
    }
}
