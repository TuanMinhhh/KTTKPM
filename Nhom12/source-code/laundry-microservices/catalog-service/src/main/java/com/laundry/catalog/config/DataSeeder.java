package com.laundry.catalog.config;

import com.laundry.catalog.domain.PricingUnit;
import com.laundry.catalog.domain.ServiceType;
import com.laundry.catalog.repository.CatalogRepository;
import com.laundry.catalog.service.CatalogService;
import com.laundry.common.security.CurrentUser;
import java.util.List;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

/** Dữ liệu mẫu: 5 dịch vụ (DV001–DV005) và gói Combo (GD001), giống báo cáo 04/12. */
@Component
public class DataSeeder implements CommandLineRunner {
    private final CatalogService catalog;
    private final CatalogRepository repo;

    public DataSeeder(CatalogService catalog, CatalogRepository repo) {
        this.catalog = catalog;
        this.repo = repo;
    }

    @Override
    public void run(String... args) {
        if (!repo.findAll().isEmpty()) {
            return;
        }
        CurrentUser admin = CurrentUser.SYSTEM;
        String wash = catalog.addService(admin, "Giặt thường", ServiceType.WASH, PricingUnit.KG, 25_000).id();
        String dry = catalog.addService(admin, "Sấy khô", ServiceType.DRY, PricingUnit.KG, 10_000).id();
        String ironKg = catalog.addService(admin, "Là ủi theo kg", ServiceType.IRON, PricingUnit.KG, 18_000).id();
        catalog.addService(admin, "Là ủi theo món", ServiceType.IRON, PricingUnit.ITEM, 12_000);
        catalog.addService(admin, "Giặt khô", ServiceType.DRY_CLEAN, PricingUnit.ITEM, 60_000);
        catalog.createPackage(admin, "Combo Giặt-Sấy-Là", 10, List.of(wash, dry, ironKg));
    }
}
