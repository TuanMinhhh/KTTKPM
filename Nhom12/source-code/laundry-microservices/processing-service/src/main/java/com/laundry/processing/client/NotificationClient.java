package com.laundry.processing.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

/** Gọi REST sang notification-service để gửi thông báo cho khách hàng. */
@FeignClient(name = "notification-service")
public interface NotificationClient {

    @PostMapping("/api/notifications/order-status")
    void orderStatusChanged(@RequestBody OrderStatusNotice notice);

    record OrderStatusNotice(String orderId, String customerId, String customerPhone, String status, String statusLabel) {}
}
