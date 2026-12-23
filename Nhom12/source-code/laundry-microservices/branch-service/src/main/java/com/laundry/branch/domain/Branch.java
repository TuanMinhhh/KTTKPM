package com.laundry.branch.domain;

/** Chi nhánh. Mỗi đơn hàng thuộc một chi nhánh (QĐ04). */
public record Branch(String id, String name, String address, String phone, boolean active) {
    public Branch withActive(boolean value) {
        return new Branch(id, name, address, phone, value);
    }
}
