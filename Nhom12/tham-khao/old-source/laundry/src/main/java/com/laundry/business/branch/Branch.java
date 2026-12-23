package com.laundry.business.branch;

public record Branch(String id, String name, String address, String phone, boolean active) {
    public Branch withActive(boolean value) {
        return new Branch(id, name, address, phone, value);
    }
}
