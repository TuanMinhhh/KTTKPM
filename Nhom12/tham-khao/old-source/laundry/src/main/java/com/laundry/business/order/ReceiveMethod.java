package com.laundry.business.order;

/** QĐ01: mỗi đơn chỉ chọn một trong hai hình thức tiếp nhận, cả hai đều miễn phí giao nhận. */
public enum ReceiveMethod {
    AT_STORE("Khách mang đồ đến cửa hàng"), HOME_PICKUP("Nhân viên đến lấy đồ tận nơi");

    private final String label;
    ReceiveMethod(String label) { this.label = label; }
    public String label() { return label; }
}
