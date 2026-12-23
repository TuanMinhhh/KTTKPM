package com.laundry.business.catalog;

import java.util.Set;

/** Mẫu Composite (Component): dịch vụ đơn lẻ và gói dịch vụ được đối xử như nhau. */
public interface ServiceComponent {
    String id();
    String name();
    PricingUnit unit();
    long unitPrice();
    Set<ServiceType> types();

    /** Tính tiền cho một số lượng bằng Strategy phù hợp với đơn vị tính. */
    default long priceFor(double quantity) {
        return PricingStrategies.forUnit(unit()).calculate(unitPrice(), quantity);
    }

    default int leafCount() {
        return 1;
    }
}
