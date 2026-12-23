package com.laundry.notification.service;

import com.laundry.common.BusinessException;
import com.laundry.common.IdGenerator;
import com.laundry.common.SystemConfig;
import com.laundry.common.security.AccessLevel;
import com.laundry.common.security.AuthorizationService;
import com.laundry.common.security.CurrentUser;
import com.laundry.common.security.ModuleId;
import com.laundry.notification.domain.Notification;
import com.laundry.notification.domain.SmsSender;
import com.laundry.notification.repository.NotificationRepository;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.stereotype.Service;

/**
 * M07: gửi thông báo cho khách khi trạng thái đơn thay đổi (FR09).
 * Nhận yêu cầu từ processing-service (Observer), gửi SMS qua Adapter, lưu lịch sử.
 * Cấu hình tên cửa hàng và bật/tắt SMS lấy từ SystemConfig (Singleton).
 */
@Service
public class NotificationService {
    private final SmsSender sms;
    private final NotificationRepository repo;
    private final AuthorizationService auth;

    public NotificationService(SmsSender sms, NotificationRepository repo, AuthorizationService auth) {
        this.sms = sms;
        this.repo = repo;
        this.auth = auth;
    }

    /** Thông tin processing-service gửi sang. */
    public record OrderStatusNotice(String orderId, String customerId, String customerPhone, String status, String statusLabel) {}

    /** API nội bộ (Gateway chặn khi gọi từ bên ngoài): processing-service gọi mỗi khi trạng thái đơn đổi. */
    public Notification orderStatusChanged(OrderStatusNotice n) {
        if (n == null || n.orderId() == null || n.orderId().isBlank() || n.statusLabel() == null) {
            throw new BusinessException("Thiếu mã đơn hoặc trạng thái.");
        }
        SystemConfig config = SystemConfig.getInstance();
        String content = String.format("[%s] Đơn %s của quý khách: %s.", config.getStoreName(), n.orderId(), n.statusLabel());
        boolean sent = config.isSmsEnabled() && sms.send(n.customerPhone(), content);
        return repo.save(new Notification(IdGenerator.next("TB"), n.customerId(), n.orderId(), n.customerPhone(),
            content, LocalDateTime.now(), sent));
    }

    public List<Notification> history(String orderId) {
        return repo.findByOrderId(orderId);
    }

    public List<Notification> history(CurrentUser actor, String orderId) {
        auth.require(actor, ModuleId.M07, AccessLevel.VIEW);
        return repo.findByOrderId(orderId);
    }

    public List<Notification> all(CurrentUser actor) {
        auth.require(actor, ModuleId.M07, AccessLevel.VIEW);
        return repo.findAll();
    }

    public void requireView(CurrentUser actor) {
        auth.require(actor, ModuleId.M07, AccessLevel.VIEW);
    }

    public void requireAdmin(CurrentUser actor) {
        auth.require(actor, ModuleId.M08, AccessLevel.MANAGE);   // chỉ quản trị viên
    }
}
