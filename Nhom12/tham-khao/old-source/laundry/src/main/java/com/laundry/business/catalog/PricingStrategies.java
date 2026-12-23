package com.laundry.business.catalog;

/** Chọn Strategy phù hợp với đơn vị tính của dịch vụ. */
public final class PricingStrategies {
    private static final PricingStrategy PER_KG = new PerKgPricing();
    private static final PricingStrategy PER_ITEM = new PerItemPricing();

    private PricingStrategies() {}

    public static PricingStrategy forUnit(PricingUnit unit) {
        return unit == PricingUnit.KG ? PER_KG : PER_ITEM;
    }
}
