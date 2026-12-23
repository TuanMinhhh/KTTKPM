package com.laundry.data;

import com.laundry.business.notification.Notification;
import com.laundry.business.notification.NotificationRepository;
import java.util.List;

public class InMemoryNotificationRepository extends InMemoryStore<Notification> implements NotificationRepository {
    @Override public Notification save(Notification n) { return put(n.id(), n); }
    @Override public List<Notification> findByOrderId(String orderId) {
        return values().stream().filter(n -> n.orderId().equals(orderId)).toList();
    }
    @Override public List<Notification> findAll() { return values(); }
}
