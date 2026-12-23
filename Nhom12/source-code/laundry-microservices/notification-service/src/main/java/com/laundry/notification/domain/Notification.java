package com.laundry.notification.domain;

import java.time.LocalDateTime;

/** Một thông báo đã gửi (hoặc gửi thất bại) cho khách hàng. */
public record Notification(String id, String customerId, String orderId, String phone, String content,
                           LocalDateTime time, boolean sent) {}
