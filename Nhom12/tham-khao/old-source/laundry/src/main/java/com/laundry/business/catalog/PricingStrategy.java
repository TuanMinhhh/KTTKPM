package com.laundry.business.catalog;

/** Mẫu Strategy: giao diện chung của các cách tính giá (theo kg, theo món). */
public interface PricingStrategy {
    long calculate(long unitPrice, double quantity);
}
