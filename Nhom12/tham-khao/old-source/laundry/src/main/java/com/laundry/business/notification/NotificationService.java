package com.laundry.business.notification;

import com.laundry.business.customer.Customer;
import com.laundry.business.customer.CustomerApi;
import com.laundry.business.processing.OrderStatusEvent;
import com.laundry.business.processing.OrderStatusListener;
import com.laundry.common.IdGenerator;
import com.laundry.common.SystemConfig;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Module M07: Observer cụ thể, tự động gửi thông báo cho khách khi trạng thái đơn đổi (FR09).
 * Chỉ phụ thuộc M02 (lấy số điện thoại) và giao diện SmsSender.
 */
public class NotificationService implements OrderStatusListener {
    private final CustomerApi customers;
    private final SmsSender sms;
    private final NotificationRepository repo;

    public NotificationService(CustomerApi customers, SmsSender sms, NotificationRepository repo) {
        this.customers = customers;
        this.sms = sms;
        this.repo = repo;
    }

    @Override
    public void onStatusChanged(OrderStatusEvent e) {
        if (!SystemConfig.getInstance().isSmsEnabled()) {
            return;
        }
        Customer c = customers.get(e.customerId());
        String content = String.format("[%s] Đơn %s của quý khách: %s.",
            SystemConfig.getInstance().getStoreName(), e.orderId(), e.to().label());
        boolean sent = sms.send(c.phone(), content);
        repo.save(new Notification(IdGenerator.next("TB"), c.id(), e.orderId(), content, LocalDateTime.now(), sent));
    }

    public List<Notification> history(String orderId) {
        return repo.findByOrderId(orderId);
    }
}
