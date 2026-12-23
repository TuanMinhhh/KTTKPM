package com.laundry.business.catalog;

import com.laundry.common.BusinessException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;

/**
 * Composite (Composite) + Prototype: gói dịch vụ gồm nhiều dịch vụ thành phần.
 * Các thành phần phải cùng đơn vị tính. Giá gói = tổng giá thành phần sau khi giảm.
 * copy() nhân bản sâu để tạo nhanh gói mới từ gói mẫu.
 */
public class ServicePackage implements ServiceComponent, Prototype<ServicePackage> {
    private String id;
    private String name;
    private int discountPercent;
    private final List<ServiceComponent> children = new ArrayList<>();

    public ServicePackage(String id, String name, int discountPercent) {
        this.id = id;
        this.name = name;
        setDiscountPercent(discountPercent);
    }

    public ServicePackage add(ServiceComponent child) {
        if (!children.isEmpty() && children.get(0).unit() != child.unit()) {
            throw new BusinessException("Các dịch vụ trong gói phải cùng đơn vị tính.");
        }
        children.add(child);
        return this;
    }

    public List<ServiceComponent> children() {
        return Collections.unmodifiableList(children);
    }

    public void setIdentity(String id, String name) {
        this.id = id;
        this.name = name;
    }

    public void setDiscountPercent(int discountPercent) {
        if (discountPercent < 0 || discountPercent > 90) {
            throw new BusinessException("Tỷ lệ giảm giá phải từ 0 đến 90%.");
        }
        this.discountPercent = discountPercent;
    }

    public int discountPercent() { return discountPercent; }

    @Override public String id() { return id; }
    @Override public String name() { return name; }

    @Override
    public PricingUnit unit() {
        return children.isEmpty() ? PricingUnit.KG : children.get(0).unit();
    }

    @Override
    public long unitPrice() {
        long sum = 0;
        for (ServiceComponent c : children) {
            sum += c.unitPrice();
        }
        return Math.round(sum * (100 - discountPercent) / 100.0);
    }

    @Override
    public Set<ServiceType> types() {
        Set<ServiceType> all = EnumSet.noneOf(ServiceType.class);
        for (ServiceComponent c : children) {
            all.addAll(c.types());
        }
        return all;
    }

    @Override
    public int leafCount() {
        return children.stream().mapToInt(ServiceComponent::leafCount).sum();
    }

    /** Prototype: nhân bản sâu (gói con được nhân bản, dịch vụ đơn dùng chung). */
    @Override
    public ServicePackage copy() {
        ServicePackage clone = new ServicePackage(id + "-copy", "Bản sao của " + name, discountPercent);
        for (ServiceComponent c : children) {
            clone.children.add(c instanceof ServicePackage p ? p.copy() : c);
        }
        return clone;
    }
}
