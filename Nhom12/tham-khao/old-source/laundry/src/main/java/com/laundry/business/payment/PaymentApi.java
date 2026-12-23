package com.laundry.business.payment;

/** Giao diện công khai của M06 cho M10. */
public interface PaymentApi {
    PaymentStatus statusOf(String orderId);
    long paidAmount(String orderId);
}
