package com.laundry.business.catalog;

import java.util.EnumSet;
import java.util.Set;

/** Composite (Leaf): một dịch vụ đơn lẻ như giặt, sấy, là/ủi, giặt khô. */
public final class BasicService implements ServiceComponent {
    private final String id;
    private final String name;
    private final ServiceType type;
    private final PricingUnit unit;
    private long unitPrice;

    public BasicService(String id, String name, ServiceType type, PricingUnit unit, long unitPrice) {
        this.id = id;
        this.name = name;
        this.type = type;
        this.unit = unit;
        this.unitPrice = unitPrice;
    }

    @Override public String id() { return id; }
    @Override public String name() { return name; }
    @Override public PricingUnit unit() { return unit; }
    @Override public long unitPrice() { return unitPrice; }
    @Override public Set<ServiceType> types() { return EnumSet.of(type); }
    public void setUnitPrice(long unitPrice) { this.unitPrice = unitPrice; }
}
