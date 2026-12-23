package com.laundry.business.catalog;

import com.laundry.common.BusinessException;

/** Strategy cụ thể: tính giá theo số lượng món (phải là số nguyên dương). */
public final class PerItemPricing implements PricingStrategy {
    @Override
    public long calculate(long unitPrice, double quantity) {
        if (quantity <= 0 || quantity != Math.floor(quantity)) {
            throw new BusinessException("Số lượng món phải là số nguyên dương.");
        }
        return unitPrice * (long) quantity;
    }
}
