package com.laundry.business.processing;

import java.util.ArrayList;
import java.util.List;

/**
 * Mẫu Observer (Subject): phát sự kiện khi trạng thái đơn hàng thay đổi.
 * Lỗi của một bên nhận không làm hỏng việc xử lý đơn.
 */
public class OrderStatusPublisher {
    private final List<OrderStatusListener> listeners = new ArrayList<>();
    private int failedDeliveries;

    public void subscribe(OrderStatusListener l) { listeners.add(l); }
    public void unsubscribe(OrderStatusListener l) { listeners.remove(l); }
    public int failedDeliveries() { return failedDeliveries; }

    public void publish(OrderStatusEvent event) {
        for (OrderStatusListener l : List.copyOf(listeners)) {
            try {
                l.onStatusChanged(event);
            } catch (RuntimeException ex) {
                failedDeliveries++;
            }
        }
    }
}
