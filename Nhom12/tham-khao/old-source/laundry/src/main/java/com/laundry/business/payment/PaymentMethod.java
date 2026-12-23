package com.laundry.business.payment;

public enum PaymentMethod {
    CASH("Tiền mặt"), BANK_TRANSFER("Chuyển khoản"), ONLINE("Cổng thanh toán trực tuyến");

    private final String label;
    PaymentMethod(String label) { this.label = label; }
    public String label() { return label; }
}
