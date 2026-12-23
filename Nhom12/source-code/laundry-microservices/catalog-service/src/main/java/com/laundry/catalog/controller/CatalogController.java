package com.laundry.catalog.controller;

import com.laundry.catalog.domain.PricingUnit;
import com.laundry.catalog.domain.ServiceType;
import com.laundry.catalog.service.CatalogService;
import com.laundry.common.security.CurrentUser;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/** REST API của catalog-service. */
@RestController
@RequestMapping("/api/catalog")
public class CatalogController {
    private final CatalogService catalog;

    public CatalogController(CatalogService catalog) {
        this.catalog = catalog;
    }

    public record ServiceRequest(String name, ServiceType type, PricingUnit unit, long unitPrice) {}

    public record PriceRequest(long unitPrice) {}

    public record PackageRequest(String name, int discountPercent, List<String> componentIds) {}

    public record CopyRequest(String name, int discountPercent) {}

    @GetMapping("/services")
    public List<ServiceView> all() {
        return catalog.all().stream().map(ServiceView::of).toList();
    }

    @GetMapping("/services/{id}")
    public ServiceView get(@PathVariable String id) {
        return ServiceView.of(catalog.get(id));
    }

    /** Báo giá – được order-service gọi để lấy giá hiện hành khi tạo đơn (QĐ06). */
    @GetMapping("/services/{id}/quote")
    public CatalogService.Quote quote(@PathVariable String id, @RequestParam double quantity) {
        return catalog.quote(id, quantity);
    }

    @PostMapping("/services")
    @ResponseStatus(HttpStatus.CREATED)
    public ServiceView add(CurrentUser actor, @RequestBody ServiceRequest req) {
        return ServiceView.of(catalog.addService(actor, req.name(), req.type(), req.unit(), req.unitPrice()));
    }

    @PutMapping("/services/{id}/price")
    public ServiceView updatePrice(CurrentUser actor, @PathVariable String id, @RequestBody PriceRequest req) {
        catalog.updatePrice(actor, id, req.unitPrice());
        return ServiceView.of(catalog.get(id));
    }

    @PostMapping("/packages")
    @ResponseStatus(HttpStatus.CREATED)
    public ServiceView createPackage(CurrentUser actor, @RequestBody PackageRequest req) {
        return ServiceView.of(catalog.createPackage(actor, req.name(), req.discountPercent(), req.componentIds()));
    }

    @PostMapping("/packages/{id}/copy")
    @ResponseStatus(HttpStatus.CREATED)
    public ServiceView copyPackage(CurrentUser actor, @PathVariable String id, @RequestBody CopyRequest req) {
        return ServiceView.of(catalog.copyPackage(actor, id, req.name(), req.discountPercent()));
    }
}
