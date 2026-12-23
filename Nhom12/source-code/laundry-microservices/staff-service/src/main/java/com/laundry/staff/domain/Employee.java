package com.laundry.staff.domain;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.laundry.common.security.Role;

/** Nhân viên và tài khoản đăng nhập. Mật khẩu không bao giờ trả ra API (@JsonIgnore). */
public record Employee(String id, String name, Role role, String branchId, String username,
                       @JsonIgnore String password) {

    public String roleLabel() {
        return role.label();
    }
}
