package com.laundry.processing.domain;

public enum StatusCode {
    RECEIVED("Đã tiếp nhận"), WASHING("Đang giặt"), IRONING("Đang ủi/hoàn thiện"),
    READY("Sẵn sàng giao"), DELIVERING("Đang giao"), COMPLETED("Hoàn tất");

    private final String label;
    StatusCode(String label) { this.label = label; }
    public String label() { return label; }
}
