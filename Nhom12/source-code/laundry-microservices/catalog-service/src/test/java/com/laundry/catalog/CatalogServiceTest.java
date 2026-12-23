package com.laundry.catalog;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.laundry.catalog.domain.BasicService;
import com.laundry.catalog.domain.PricingUnit;
import com.laundry.catalog.domain.ServicePackage;
import com.laundry.catalog.domain.ServiceType;
import com.laundry.catalog.repository.CatalogRepository;
import com.laundry.catalog.service.CatalogService;
import com.laundry.common.AccessDeniedException;
import com.laundry.common.db.Db;
import com.laundry.common.BusinessException;
import com.laundry.common.security.AuthorizationService;
import com.laundry.common.security.CurrentUser;
import com.laundry.common.security.Role;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class CatalogServiceTest {
    private final CurrentUser admin = CurrentUser.SYSTEM;
    private CatalogService catalog;
    private BasicService wash;
    private BasicService ironItem;
    private ServicePackage combo;

    @BeforeEach
    void setUp() {
        catalog = new CatalogService(new CatalogRepository(Db.memory()), new AuthorizationService());
        wash = catalog.addService(admin, "Giặt thường", ServiceType.WASH, PricingUnit.KG, 25_000);
        BasicService dry = catalog.addService(admin, "Sấy khô", ServiceType.DRY, PricingUnit.KG, 10_000);
        BasicService ironKg = catalog.addService(admin, "Là ủi theo kg", ServiceType.IRON, PricingUnit.KG, 18_000);
        ironItem = catalog.addService(admin, "Là ủi theo món", ServiceType.IRON, PricingUnit.ITEM, 12_000);
        combo = catalog.createPackage(admin, "Combo", 10, List.of(wash.id(), dry.id(), ironKg.id()));
    }

    @Test
    @DisplayName("TC02 - Composite: giá gói Combo = (25.000 + 10.000 + 18.000) giảm 10% = 47.700 đ/kg")
    void tc02_compositePrice() {
        assertEquals(47_700L, combo.unitPrice());
    }

    @Test
    @DisplayName("TC03 - Composite: thêm dịch vụ tính theo món vào gói tính theo kg bị từ chối")
    void tc03_compositeUnitMismatch() {
        assertThrows(BusinessException.class, () -> combo.add(ironItem));
    }

    @Test
    @DisplayName("TC04 - Strategy: 2,5 kg giặt thường = 62.500 đ")
    void tc04_perKg() {
        assertEquals(62_500L, wash.priceFor(2.5));
        assertEquals(62_500L, catalog.quote(wash.id(), 2.5).amount());
    }

    @Test
    @DisplayName("TC05 - Strategy: 3 món = 36.000 đ; 2,5 món không hợp lệ")
    void tc05_perItem() {
        assertEquals(36_000L, ironItem.priceFor(3));
        assertThrows(BusinessException.class, () -> ironItem.priceFor(2.5));
    }

    @Test
    @DisplayName("TC06 - Prototype: nhân bản Combo, đổi giảm giá 15% → 45.050 đ; gói gốc vẫn 47.700 đ")
    void tc06_prototype() {
        ServicePackage copy = catalog.copyPackage(admin, combo.id(), "Combo Mùa hè", 15);
        assertEquals(3, copy.leafCount());
        assertEquals(45_050L, copy.unitPrice());
        assertEquals(47_700L, combo.unitPrice());
        assertNotEquals(combo.id(), copy.id());
    }

    @Test
    @DisplayName("Strategy: số lượng không hợp lệ (NaN, vô cực, quá 1000, đơn giá quá lớn) bị từ chối")
    void invalidQuantities() {
        assertThrows(BusinessException.class, () -> catalog.quote(wash.id(), Double.NaN));
        assertThrows(BusinessException.class, () -> catalog.quote(wash.id(), Double.POSITIVE_INFINITY));
        assertThrows(BusinessException.class, () -> catalog.quote(ironItem.id(), 1e18));
        assertThrows(BusinessException.class, () -> catalog.updatePrice(admin, wash.id(), 50_000_000));
    }

    @Test
    @DisplayName("TC26 (phần catalog) - Phân quyền: nhân viên tiếp nhận không được đổi giá")
    void tc26_receptionCannotChangePrice() {
        CurrentUser reception = CurrentUser.of("NV002", Role.RECEPTION);
        assertThrows(AccessDeniedException.class, () -> catalog.updatePrice(reception, wash.id(), 1_000));
    }
}
