package com.laundry.processing.domain;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Mẫu Observer – vai trò Subject. Ở đây Subject là một bộ phát sự kiện riêng (event dispatcher)
 * thay cho chính đối tượng OrderProcessing, để ProcessingService chỉ cần gọi publish().
 * publish() bắt lỗi của từng Observer: một bên nhận lỗi không làm hỏng việc xử lý đơn.
 */
public class OrderStatusPublisher {
    private final List<OrderStatusListener> listeners = new CopyOnWriteArrayList<>();
    private final AtomicInteger failedDeliveries = new AtomicInteger();

    public void subscribe(OrderStatusListener l) { listeners.add(l); }
    public void unsubscribe(OrderStatusListener l) { listeners.remove(l); }
    public int failedDeliveries() { return failedDeliveries.get(); }

    public void publish(OrderStatusEvent event) {
        for (OrderStatusListener l : listeners) {
            try {
                l.onStatusChanged(event);
            } catch (RuntimeException ex) {
                failedDeliveries.incrementAndGet();
            }
        }
    }
}
