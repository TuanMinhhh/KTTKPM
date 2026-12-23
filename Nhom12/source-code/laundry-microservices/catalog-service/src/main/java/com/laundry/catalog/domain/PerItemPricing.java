package com.laundry.catalog.domain;

import com.laundry.common.BusinessException;

/** Strategy cụ thể: tính giá theo số lượng món (phải là số nguyên dương). */
public final class PerItemPricing implements PricingStrategy {
    @Override
    public long calculate(long unitPrice, double quantity) {
        if (!Double.isFinite(quantity) || quantity <= 0 || quantity != Math.floor(quantity) || quantity > MAX_QUANTITY) {
            throw new BusinessException("Số lượng món phải là số nguyên dương, không quá " + (int) MAX_QUANTITY + ".");
        }
        return unitPrice * (long) quantity;
    }
}
