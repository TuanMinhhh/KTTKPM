package com.laundry.common;

/** Lỗi vi phạm quy tắc nghiệp vụ (QĐ01–QĐ07) hoặc dữ liệu không hợp lệ. Trả về HTTP 400. */
public class BusinessException extends RuntimeException {
    public BusinessException(String message) {
        super(message);
    }
}
