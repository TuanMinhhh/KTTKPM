package com.laundry.notification;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.laundry.notification.domain.Notification;
import com.laundry.common.db.Db;
import com.laundry.notification.integration.ExternalSmsApi;
import com.laundry.notification.integration.SmsSenderAdapter;
import com.laundry.notification.repository.NotificationRepository;
import com.laundry.notification.service.NotificationService;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class NotificationServiceTest {
    private ExternalSmsApi smsApi;
    private NotificationService notifications;

    @BeforeEach
    void setUp() {
        smsApi = new ExternalSmsApi();
        notifications = new NotificationService(new SmsSenderAdapter(smsApi), new NotificationRepository(Db.memory()),
            new com.laundry.common.security.AuthorizationService());
    }

    private void notify(String label) {
        notifications.orderStatusChanged(new NotificationService.OrderStatusNotice("DH001", "KH001", "0901234567", "X", label));
    }

    @Test
    @DisplayName("TC15 (phía nhận) - Observer + Adapter: 4 lần đổi trạng thái → 4 thông báo, 4 SMS tới +84901234567")
    void tc15_fourNotifications() {
        notify("Đã tiếp nhận");
        notify("Đang giặt");
        notify("Đang ủi/hoàn thiện");
        notify("Sẵn sàng giao");
        assertEquals(4, notifications.history("DH001").size());
        assertEquals(4, smsApi.outbox().size());
        assertTrue(smsApi.outbox().get(0).startsWith("+84901234567"));
    }

    @Test
    @DisplayName("TC17 - Adapter: nhà cung cấp SMS lỗi 500 → thông báo được ghi nhận là chưa gửi")
    void tc17_smsFailure() {
        smsApi.setFailing(true);
        notify("Đang giặt");
        List<Notification> list = notifications.history("DH001");
        assertFalse(list.get(list.size() - 1).sent());
    }
}
