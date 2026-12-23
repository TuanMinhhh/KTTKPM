package com.laundry.catalog.domain;

import com.laundry.common.BusinessException;

/** Strategy cụ thể: tính giá theo khối lượng (kg), làm tròn đến đồng. */
public final class PerKgPricing implements PricingStrategy {
    @Override
    public long calculate(long unitPrice, double quantity) {
        if (!Double.isFinite(quantity) || quantity <= 0 || quantity > MAX_QUANTITY) {
            throw new BusinessException("Khối lượng phải lớn hơn 0 và không quá " + (int) MAX_QUANTITY + " kg.");
        }
        return Math.round(unitPrice * quantity);
    }
}
