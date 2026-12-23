package com.laundry.common;

/** Lỗi người dùng không có quyền thao tác trên module (NFR02). */
public class AccessDeniedException extends RuntimeException {
    public AccessDeniedException(String message) {
        super(message);
    }
}
