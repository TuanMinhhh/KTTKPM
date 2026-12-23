package com.laundry.business.staff;

/**
 * Ma trận truy cập module theo vai trò, cài đặt đúng Bảng 2.5 của báo cáo.
 * Mỗi chuỗi là một module (M01..M10); mỗi ký tự là một vai trò theo thứ tự
 * RECEPTION, PROCESSOR, COURIER, WAREHOUSE, ADMIN.
 * M = thao tác (●), V = chỉ xem (○), N = không truy cập (–).
 */
public final class AccessPolicy {
    private static final String[] MATRIX = {
        "VNNNM", // M01 Dịch vụ & Bảng giá
        "MNVNV", // M02 Khách hàng
        "MVVNV", // M03 Đơn hàng
        "VMVNV", // M04 Xử lý đơn
        "MNMNM", // M05 Giao nhận & GPS
        "MNNNV", // M06 Thanh toán
        "VNNNV", // M07 Thông báo
        "NNNNM", // M08 Nhân viên & Phân quyền
        "NNNMM", // M09 Chi nhánh & Kho
        "NNNNV"  // M10 Báo cáo thống kê
    };

    private AccessPolicy() {}

    public static AccessLevel levelOf(Role role, ModuleId module) {
        char c = MATRIX[module.ordinal()].charAt(role.ordinal());
        return switch (c) {
            case 'M' -> AccessLevel.MANAGE;
            case 'V' -> AccessLevel.VIEW;
            default -> AccessLevel.NONE;
        };
    }
}
