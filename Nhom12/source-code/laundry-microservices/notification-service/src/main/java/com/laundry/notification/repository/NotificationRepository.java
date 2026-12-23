package com.laundry.notification.repository;

import com.laundry.notification.domain.Notification;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Repository;

/** Kho dữ liệu thông báo (in-memory) của notification-service. */
@Repository
public class NotificationRepository {
    private final List<Notification> data = new ArrayList<>();

    public synchronized Notification save(Notification n) {
        data.add(n);
        return n;
    }

    public synchronized List<Notification> findByOrderId(String orderId) {
        return data.stream().filter(n -> orderId != null && orderId.equals(n.orderId())).toList();
    }

    public synchronized List<Notification> findAll() {
        return List.copyOf(new ArrayList<>(data));
    }
}
