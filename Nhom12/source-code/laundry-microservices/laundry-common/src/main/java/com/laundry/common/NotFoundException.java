package com.laundry.common;

/** Không tìm thấy dữ liệu. Trả về HTTP 404. */
public class NotFoundException extends BusinessException {
    public NotFoundException(String message) {
        super(message);
    }
}
