package com.laundry.common.security;

/** 10 module nghiệp vụ (Bảng 1.3). Thứ tự khai báo trùng thứ tự hàng của ma trận phân quyền. */
public enum ModuleId {
    M01("Dịch vụ & Bảng giá"),
    M02("Khách hàng"),
    M03("Đơn hàng"),
    M04("Xử lý đơn"),
    M05("Giao nhận & GPS"),
    M06("Thanh toán"),
    M07("Thông báo"),
    M08("Nhân viên & Phân quyền"),
    M09("Chi nhánh & Kho"),
    M10("Báo cáo thống kê");

    private final String label;
    ModuleId(String label) { this.label = label; }
    public String label() { return label; }
}
