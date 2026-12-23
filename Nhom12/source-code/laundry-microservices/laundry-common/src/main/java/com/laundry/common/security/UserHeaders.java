package com.laundry.common.security;

/** Tên các header mang thông tin người dùng: UI → API Gateway → service → service. */
public final class UserHeaders {
    public static final String USER_ID = "X-User-Id";
    public static final String USER_ROLE = "X-User-Role";
    public static final String USER_BRANCH = "X-User-Branch";

    private UserHeaders() {}
}
