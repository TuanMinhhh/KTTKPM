package com.laundry.catalog.service;

import com.laundry.catalog.domain.BasicService;
import com.laundry.catalog.domain.PricingUnit;
import com.laundry.catalog.domain.ServiceComponent;
import com.laundry.catalog.domain.ServicePackage;
import com.laundry.catalog.domain.ServiceType;
import com.laundry.catalog.repository.CatalogRepository;
import com.laundry.common.BusinessException;
import com.laundry.common.IdGenerator;
import com.laundry.common.NotFoundException;
import com.laundry.common.security.AccessLevel;
import com.laundry.common.security.AuthorizationService;
import com.laundry.common.security.CurrentUser;
import com.laundry.common.security.ModuleId;
import java.util.List;
import org.springframework.stereotype.Service;

/** M01: quản lý dịch vụ, gói dịch vụ và bảng giá. */
@Service
public class CatalogService {
    private final CatalogRepository repo;
    private final AuthorizationService auth;

    public CatalogService(CatalogRepository repo, AuthorizationService auth) {
        this.repo = repo;
        this.auth = auth;
    }

    public BasicService addService(CurrentUser actor, String name, ServiceType type, PricingUnit unit, long unitPrice) {
        auth.require(actor, ModuleId.M01, AccessLevel.MANAGE);
        if (name == null || name.isBlank() || type == null || unit == null) {
            throw new BusinessException("Tên, loại dịch vụ và đơn vị tính là bắt buộc.");
        }
        if (unitPrice <= 0 || unitPrice > 10_000_000) {
            throw new BusinessException("Đơn giá phải lớn hơn 0 và không quá 10.000.000 đ.");
        }
        BasicService s = new BasicService(IdGenerator.next("DV"), name.trim(), type, unit, unitPrice);
        repo.save(s);
        return s;
    }

    /** Composite: gói dịch vụ chứa nhiều dịch vụ (hoặc gói con) và được tính giá như một dịch vụ. */
    public ServicePackage createPackage(CurrentUser actor, String name, int discountPercent, List<String> componentIds) {
        auth.require(actor, ModuleId.M01, AccessLevel.MANAGE);
        ServicePackage pkg = new ServicePackage(IdGenerator.next("GD"), name, discountPercent);
        for (String cid : componentIds == null ? List.<String>of() : componentIds) {
            pkg.add(get(cid));
        }
        if (pkg.children().isEmpty()) {
            throw new BusinessException("Gói dịch vụ phải có ít nhất một dịch vụ thành phần.");
        }
        repo.save(pkg);
        return pkg;
    }

    /** Prototype: tạo gói mới bằng cách nhân bản gói mẫu rồi điều chỉnh tên, mức giảm. */
    public ServicePackage copyPackage(CurrentUser actor, String packageId, String newName, int newDiscountPercent) {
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

    public void updatePrice(CurrentUser actor, String serviceId, long newUnitPrice) {
        auth.require(actor, ModuleId.M01, AccessLevel.MANAGE);
        if (newUnitPrice <= 0 || newUnitPrice > 10_000_000) {
            throw new BusinessException("Đơn giá phải lớn hơn 0 và không quá 10.000.000 đ.");
        }
        if (!(get(serviceId) instanceof BasicService s)) {
            throw new BusinessException("Giá của gói dịch vụ được tính từ các dịch vụ thành phần.");
        }
        s.setUnitPrice(newUnitPrice);
        repo.save(s);
    }

    /** Báo giá cho một số lượng: Strategy tính theo kg hoặc theo món. order-service gọi khi tạo đơn. */
    public Quote quote(String serviceId, double quantity) {
        ServiceComponent s = get(serviceId);
        long amount = s.priceFor(quantity);
        return new Quote(s.id(), s.name(), s.unit().name(), s.unitPrice(), quantity, amount,
            s.types().stream().map(Enum::name).toList());
    }

    public ServiceComponent get(String id) {
        return repo.findById(id).orElseThrow(() -> new NotFoundException("Không tìm thấy dịch vụ " + id));
    }

    public List<ServiceComponent> all() {
        return repo.findAll();
    }

    /** Kết quả báo giá trả cho service khác. */
    public record Quote(String serviceId, String serviceName, String unit, long unitPrice,
                        double quantity, long amount, List<String> types) {}
}
