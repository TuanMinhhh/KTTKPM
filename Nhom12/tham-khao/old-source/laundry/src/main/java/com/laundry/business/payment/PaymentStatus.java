package com.laundry.business.payment;

public enum PaymentStatus {
    UNPAID("Chưa thanh toán"), PAID("Đã thanh toán"), FAILED("Thanh toán thất bại");

    private final String label;
    PaymentStatus(String label) { this.label = label; }
    public String label() { return label; }
}
