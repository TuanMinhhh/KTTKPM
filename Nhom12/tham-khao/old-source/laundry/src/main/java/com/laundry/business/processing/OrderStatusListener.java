package com.laundry.business.processing;

/** Mẫu Observer (Observer): bên quan tâm đến việc đổi trạng thái đơn hàng, ví dụ module Thông báo. */
public interface OrderStatusListener {
    void onStatusChanged(OrderStatusEvent event);
}
