package com.laundry.business.catalog;

import com.laundry.common.BusinessException;

/** Strategy cụ thể: tính giá theo khối lượng (kg), làm tròn đến đồng. */
public final class PerKgPricing implements PricingStrategy {
    @Override
    public long calculate(long unitPrice, double quantity) {
        if (quantity <= 0) {
            throw new BusinessException("Khối lượng phải lớn hơn 0.");
        }
        return Math.round(unitPrice * quantity);
    }
}
