package com.laundry.payment.domain;

import java.time.LocalDateTime;

public record Payment(String id, String orderId, PaymentMethod method, long amount, PaymentStatus status,
                      String reference, LocalDateTime time, String message) {}
