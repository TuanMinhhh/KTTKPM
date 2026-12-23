package com.laundry.common;

/** Chưa đăng nhập hoặc sai tên đăng nhập/mật khẩu. Trả về HTTP 401. */
public class UnauthenticatedException extends RuntimeException {
    public UnauthenticatedException(String message) {
        super(message);
    }
}
