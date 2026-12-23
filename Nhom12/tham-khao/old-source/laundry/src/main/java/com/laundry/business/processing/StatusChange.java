package com.laundry.business.processing;

import java.time.LocalDateTime;

/** Một lần đổi trạng thái (from = null với trạng thái đầu tiên). */
public record StatusChange(String orderId, StatusCode from, StatusCode to, String byEmployeeId, LocalDateTime time) {}
