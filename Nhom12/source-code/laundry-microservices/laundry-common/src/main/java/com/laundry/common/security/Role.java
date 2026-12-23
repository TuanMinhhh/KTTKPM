package com.laundry.common.security;

/** Vai trò nhân viên. Thứ tự khai báo trùng thứ tự cột của ma trận phân quyền (Bảng 2.5). */
public enum Role {
    RECEPTION("Nhân viên tiếp nhận"),
    PROCESSOR("Nhân viên xử lý"),
    COURIER("Nhân viên giao nhận"),
    WAREHOUSE("Nhân viên quản lý kho"),
    ADMIN("Quản trị viên");

    private final String label;
    Role(String label) { this.label = label; }
    public String label() { return label; }
}
