package com.laundry.common.security;

/** Người dùng đang thao tác, đọc từ header X-User-* do giao diện gửi kèm sau khi đăng nhập. */
public record CurrentUser(String id, Role role, String branchId) {

    /** Tài khoản hệ thống, chỉ dùng khi nạp dữ liệu mẫu lúc service khởi động. */
    public static final CurrentUser SYSTEM = new CurrentUser("SYSTEM", Role.ADMIN, null);

    public static CurrentUser of(String id, Role role) {
        return new CurrentUser(id, role, null);
    }
}
