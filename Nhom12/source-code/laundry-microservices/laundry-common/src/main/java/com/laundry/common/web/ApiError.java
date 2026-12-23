package com.laundry.common.web;

import java.time.LocalDateTime;

/** Định dạng lỗi thống nhất mà mọi service trả về cho giao diện. */
public record ApiError(int status, String error, String message, String path, LocalDateTime timestamp) {}
