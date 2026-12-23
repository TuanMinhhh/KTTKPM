package com.laundry.processing.domain;

public enum DeliveryStatus {
    PENDING("Chờ phân công"), ASSIGNED("Đã phân công"), PICKED_UP("Đã lấy đồ"), DELIVERED("Đã trả đồ");

    private final String label;
    DeliveryStatus(String label) { this.label = label; }
    public String label() { return label; }
}
