package com.laundry;

import com.laundry.business.branch.Branch;
import com.laundry.business.branch.Material;
import com.laundry.business.catalog.BasicService;
import com.laundry.business.catalog.PricingUnit;
import com.laundry.business.catalog.ServicePackage;
import com.laundry.business.catalog.ServiceType;
import com.laundry.business.customer.Customer;
import com.laundry.business.staff.Employee;
import com.laundry.business.staff.Role;
import java.util.List;

/** Dữ liệu mẫu dùng chung cho demo và kiểm thử. */
public final class DemoData {
    public final Employee admin;
    public final Branch branch1;
    public final Branch branch2;
    public final Employee reception;
    public final Employee processor;
    public final Employee courier;
    public final Employee warehouse;
    public final BasicService wash;
    public final BasicService dry;
    public final BasicService ironKg;
    public final BasicService ironItem;
    public final BasicService dryClean;
    public final ServicePackage combo;
    public final Customer customerA;
    public final Customer customerB;
    public final Material detergent;

    public DemoData(Application app) {
        admin = app.staff.bootstrapAdmin("Nguyễn Quản Trị", null);
        branch1 = app.branches.add(admin, "Chi nhánh Cầu Giấy", "100 Cầu Giấy, Hà Nội", "02411112222");
        branch2 = app.branches.add(admin, "Chi nhánh Thanh Xuân", "25 Nguyễn Trãi, Hà Nội", "02433334444");
        reception = app.staff.register(admin, "Trần Thị Lễ Tân", Role.RECEPTION, branch1.id());
        processor = app.staff.register(admin, "Lê Văn Xử Lý", Role.PROCESSOR, branch1.id());
        courier = app.staff.register(admin, "Phạm Văn Giao Nhận", Role.COURIER, branch1.id());
        warehouse = app.staff.register(admin, "Hoàng Thị Kho", Role.WAREHOUSE, branch1.id());

        wash = app.catalog.addService(admin, "Giặt thường", ServiceType.WASH, PricingUnit.KG, 25_000);
        dry = app.catalog.addService(admin, "Sấy khô", ServiceType.DRY, PricingUnit.KG, 10_000);
        ironKg = app.catalog.addService(admin, "Là ủi theo kg", ServiceType.IRON, PricingUnit.KG, 18_000);
        ironItem = app.catalog.addService(admin, "Là ủi theo món", ServiceType.IRON, PricingUnit.ITEM, 12_000);
        dryClean = app.catalog.addService(admin, "Giặt khô", ServiceType.DRY_CLEAN, PricingUnit.ITEM, 60_000);
        combo = app.catalog.createPackage(admin, "Combo Giặt-Sấy-Là", 10, List.of(wash.id(), dry.id(), ironKg.id()));

        customerA = app.customers.create(reception, "Nguyễn Văn An", "0901234567", "12 Cầu Giấy, Hà Nội");
        customerB = app.customers.create(reception, "Trần Thị Bình", "0912345678", "45 Xuân Thủy, Hà Nội");
        detergent = app.inventory.addMaterial(warehouse, "Nước giặt", "lít");
    }
}
