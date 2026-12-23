package com.laundry.common;

/** Lỗi trả về từ một service khác khi gọi qua REST (Feign). Giữ nguyên mã HTTP và thông điệp gốc. */
public class RemoteServiceException extends RuntimeException {
    private final int status;

    public RemoteServiceException(int status, String message) {
        super(message);
        this.status = status;
    }

    public int status() {
        return status;
    }
}
