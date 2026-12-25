package com.laundry.processing.domain;

public enum DeliveryStatus {
    PENDING("Chờ phân công"), ASSIGNED("Đã phân công"), DELIVERING("Đang giao"), DELIVERED("Đã giao");

    private final String label;
    DeliveryStatus(String label) { this.label = label; }
    public String label() { return label; }
}
