package com.laundry.processing.domain;

import java.time.LocalDateTime;

/** Sự kiện đổi trạng thái đơn hàng mà Subject (OrderStatusPublisher) gửi tới các Observer. */
public record OrderStatusEvent(String orderId, String customerId, String customerPhone,
                               StatusCode from, StatusCode to, LocalDateTime time) {}
