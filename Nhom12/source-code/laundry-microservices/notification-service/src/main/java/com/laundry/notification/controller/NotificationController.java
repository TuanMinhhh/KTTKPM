package com.laundry.notification.controller;

import com.laundry.common.SystemConfig;
import com.laundry.common.security.CurrentUser;
import com.laundry.notification.domain.Notification;
import com.laundry.notification.integration.ExternalSmsApi;
import com.laundry.notification.service.NotificationService;
import java.util.List;
import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** REST API của notification-service. */
@RestController
@RequestMapping("/api/notifications")
public class NotificationController {
    private final NotificationService notifications;
    private final ExternalSmsApi smsApi;

    public NotificationController(NotificationService notifications, ExternalSmsApi smsApi) {
        this.notifications = notifications;
        this.smsApi = smsApi;
    }

    /** API nội bộ: processing-service gọi mỗi khi trạng thái đơn thay đổi (Gateway chặn khi gọi từ bên ngoài). */
    @PostMapping("/order-status")
    public Notification orderStatusChanged(@RequestBody NotificationService.OrderStatusNotice notice) {
        return notifications.orderStatusChanged(notice);
    }

    @GetMapping
    public List<Notification> all(CurrentUser actor) {
        return notifications.all(actor);
    }

    @GetMapping("/order/{orderId}")
    public List<Notification> ofOrder(CurrentUser actor, @PathVariable String orderId) {
        return notifications.history(actor, orderId);
    }

    /** Hộp thư đi của nhà cung cấp SMS giả lập (để thấy số đã được Adapter đổi sang +84...). */
    @GetMapping("/sms-outbox")
    public List<String> smsOutbox(CurrentUser actor) {
        notifications.requireView(actor);
        return smsApi.outbox();
    }

    /** Chỉ dùng khi demo (quản trị viên): giả lập nhà cung cấp SMS bị lỗi (trả mã 500). */
    @PostMapping("/simulate/sms-failing")
    public Map<String, Object> simulateSmsFailing(CurrentUser actor, @RequestParam boolean value) {
        notifications.requireAdmin(actor);
        smsApi.setFailing(value);
        return Map.of("smsFailing", value, "storeName", SystemConfig.getInstance().getStoreName());
    }
}
