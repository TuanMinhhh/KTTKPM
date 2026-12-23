package com.laundry.common;

/** Người dùng không có quyền thao tác (NFR02). Trả về HTTP 403. */
public class AccessDeniedException extends RuntimeException {
    public AccessDeniedException(String message) {
        super(message);
    }
}
