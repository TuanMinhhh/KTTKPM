package com.laundry.business.notification;

import java.time.LocalDateTime;

public record Notification(String id, String customerId, String orderId, String content,
                           LocalDateTime time, boolean sent) {}
