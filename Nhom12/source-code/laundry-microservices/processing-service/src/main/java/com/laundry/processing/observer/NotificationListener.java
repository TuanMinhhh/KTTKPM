package com.laundry.processing.observer;

import com.laundry.processing.client.NotificationClient;
import com.laundry.processing.domain.OrderStatusEvent;
import com.laundry.processing.domain.OrderStatusListener;
import org.springframework.stereotype.Component;

/**
 * Observer cụ thể: khi trạng thái đơn đổi, chuyển sự kiện thành yêu cầu REST sang notification-service.
 * Nhờ Observer, ProcessingService không biết gì về việc gửi thông báo; nếu notification-service tắt,
 * lỗi được OrderStatusPublisher bắt lại và việc xử lý đơn vẫn tiếp tục (cô lập lỗi).
 */
@Component
public class NotificationListener implements OrderStatusListener {
    private final NotificationClient client;

    public NotificationListener(NotificationClient client) {
        this.client = client;
    }

    @Override
    public void onStatusChanged(OrderStatusEvent e) {
        client.orderStatusChanged(new NotificationClient.OrderStatusNotice(
            e.orderId(), e.customerId(), e.customerPhone(), e.to().name(), e.to().label()));
    }
}
