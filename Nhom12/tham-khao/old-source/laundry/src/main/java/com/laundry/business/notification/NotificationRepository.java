package com.laundry.business.notification;

import java.util.List;

public interface NotificationRepository {
    Notification save(Notification n);
    List<Notification> findByOrderId(String orderId);
    List<Notification> findAll();
}
