package com.laundry.catalog.controller;

import com.laundry.catalog.domain.ServiceComponent;
import com.laundry.catalog.domain.ServicePackage;
import java.util.List;

/** Dữ liệu dịch vụ/gói trả về cho giao diện (DTO). Gói dịch vụ có thêm danh sách thành phần. */
public record ServiceView(String id, String name, String kind, String unit, String unitLabel, long unitPrice,
                          List<String> types, Integer discountPercent, List<ServiceView> children) {

    public static ServiceView of(ServiceComponent s) {
        List<String> types = s.types().stream().map(t -> t.label()).toList();
        if (s instanceof ServicePackage p) {
            return new ServiceView(p.id(), p.name(), "PACKAGE", p.unit().name(), p.unit().label(), p.unitPrice(),
                types, p.discountPercent(), p.children().stream().map(ServiceView::of).toList());
        }
        return new ServiceView(s.id(), s.name(), "BASIC", s.unit().name(), s.unit().label(), s.unitPrice(),
            types, null, List.of());
    }
}
