package com.laundry.catalog.domain;

/** Mẫu Strategy: giao diện chung của các cách tính giá (theo kg, theo món). */
public interface PricingStrategy {

    /** Giới hạn số lượng cho một dòng đơn (tránh nhập nhầm và tràn số). */
    double MAX_QUANTITY = 1000;

    long calculate(long unitPrice, double quantity);
}
