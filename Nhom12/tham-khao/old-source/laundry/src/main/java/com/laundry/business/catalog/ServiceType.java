package com.laundry.business.catalog;

public enum ServiceType {
    WASH("Giặt"), DRY("Sấy"), IRON("Là/ủi"), DRY_CLEAN("Giặt khô");

    private final String label;
    ServiceType(String label) { this.label = label; }
    public String label() { return label; }
}
