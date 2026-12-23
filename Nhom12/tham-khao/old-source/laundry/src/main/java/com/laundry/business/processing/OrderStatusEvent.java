package com.laundry.business.processing;

import java.time.LocalDateTime;

public record OrderStatusEvent(String orderId, String customerId, StatusCode from, StatusCode to, LocalDateTime time) {}
