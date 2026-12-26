package com.laundry.payment.domain;

public enum PaymentStatus {
    UNPAID("Chưa thanh toán"), PAID("Đã thanh toán"), FAILED("Chưa xác nhận được");

    private final String label;
    PaymentStatus(String label) { this.label = label; }
    public String label() { return label; }
}
