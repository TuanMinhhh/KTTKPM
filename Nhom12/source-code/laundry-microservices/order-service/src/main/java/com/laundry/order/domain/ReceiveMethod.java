package com.laundry.order.domain;

/**
 * QĐ01: khách luôn mang đồ đến cửa hàng; khi lập đơn chọn một trong hai hình thức nhận lại đồ đã giặt
 * (cả hai đều miễn phí): khách tự đến cửa hàng lấy, hoặc nhân viên giao tận nhà.
 */
public enum ReceiveMethod {
    AT_STORE("Khách tự đến cửa hàng lấy"), HOME_DELIVERY("Giao tận nhà");

    private final String label;
    ReceiveMethod(String label) { this.label = label; }
    public String label() { return label; }
}
