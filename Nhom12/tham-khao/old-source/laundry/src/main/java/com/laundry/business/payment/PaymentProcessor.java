package com.laundry.business.payment;

/** Sản phẩm của Factory Method: bộ xử lý một phương thức thanh toán (LSP: thay thế được cho nhau). */
public interface PaymentProcessor {
    PaymentMethod method();
    PaymentResult process(String orderId, long amount);
}
