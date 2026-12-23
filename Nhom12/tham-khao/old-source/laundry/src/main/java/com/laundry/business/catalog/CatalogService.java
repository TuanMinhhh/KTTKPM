package com.laundry.business.catalog;

import com.laundry.business.staff.AccessLevel;
import com.laundry.business.staff.AuthorizationService;
import com.laundry.business.staff.Employee;
import com.laundry.business.staff.ModuleId;
import com.laundry.common.BusinessException;
import com.laundry.common.IdGenerator;
import java.util.List;

/** Module M01: quản lý dịch vụ, gói dịch vụ và bảng giá. */
public class CatalogService implements CatalogApi {
    private final CatalogRepository repo;
    private final AuthorizationService auth;

    public CatalogService(CatalogRepository repo, AuthorizationService auth) {
        this.repo = repo;
        this.auth = auth;
    }

    public BasicService addService(Employee actor, String name, ServiceType type, PricingUnit unit, long unitPrice) {
        auth.require(actor, ModuleId.M01, AccessLevel.MANAGE);
        if (unitPrice <= 0) {
            throw new BusinessException("Đơn giá phải lớn hơn 0.");
        }
        BasicService s = new BasicService(IdGenerator.next("DV"), name, type, unit, unitPrice);
        repo.save(s);
        return s;
    }

    public ServicePackage createPackage(Employee actor, String name, int discountPercent, List<String> componentIds) {
        auth.require(actor, ModuleId.M01, AccessLevel.MANAGE);
        ServicePackage pkg = new ServicePackage(IdGenerator.next("GD"), name, discountPercent);
        for (String cid : componentIds) {
            pkg.add(get(cid));
        }
        if (pkg.children().isEmpty()) {
            throw new BusinessException("Gói dịch vụ phải có ít nhất một dịch vụ thành phần.");
        }
        repo.save(pkg);
        return pkg;
    }

    /** Prototype: tạo gói mới từ gói mẫu rồi điều chỉnh tên, mức giảm. */
    public ServicePackage copyPackage(Employee actor, String packageId, String newName, int newDiscountPercent) {
        auth.require(actor, ModuleId.M01, AccessLevel.MANAGE);
        if (!(get(packageId) instanceof ServicePackage original)) {
            throw new BusinessException(packageId + " không phải là gói dịch vụ.");
        }
        ServicePackage clone = original.copy();
        clone.setIdentity(IdGenerator.next("GD"), newName);
        clone.setDiscountPercent(newDiscountPercent);
        repo.save(clone);
        return clone;
    }

    public void updatePrice(Employee actor, String serviceId, long newUnitPrice) {
        auth.require(actor, ModuleId.M01, AccessLevel.MANAGE);
        if (newUnitPrice <= 0) {
            throw new BusinessException("Đơn giá phải lớn hơn 0.");
        }
        if (!(get(serviceId) instanceof BasicService s)) {
            throw new BusinessException("Giá của gói dịch vụ được tính từ các dịch vụ thành phần.");
        }
        s.setUnitPrice(newUnitPrice);
        repo.save(s);
    }

    @Override
    public ServiceComponent get(String id) {
        return repo.findById(id).orElseThrow(() -> new BusinessException("Không tìm thấy dịch vụ " + id));
    }

    @Override
    public List<ServiceComponent> all() {
        return repo.findAll();
    }
}
