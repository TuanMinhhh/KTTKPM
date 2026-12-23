package com.laundry.processing.domain;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Context của mẫu State: lưu trạng thái xử lý hiện tại và lịch sử thay đổi của một đơn hàng.
 * Thông tin khách (mã, số điện thoại) được order-service gửi sang lúc khởi tạo để
 * processing-service không phải gọi ngược lại order-service.
 */
public class OrderProcessing {
    private final String orderId;
    private final String customerId;
    private final String customerPhone;
    private final String branchId;
    private final boolean requiresIroning;
    private OrderState state = OrderStates.initial();
    private final List<StatusChange> history = new ArrayList<>();

    public OrderProcessing(String orderId, String customerId, String customerPhone, String branchId,
                           boolean requiresIroning, String createdBy) {
        this.orderId = orderId;
        this.customerId = customerId;
        this.customerPhone = customerPhone;
        this.branchId = branchId;
        this.requiresIroning = requiresIroning;
        history.add(new StatusChange(orderId, null, state.code(), createdBy, LocalDateTime.now()));
    }

    private OrderProcessing(String orderId, String customerId, String customerPhone, String branchId,
                            boolean requiresIroning, StatusCode status, List<StatusChange> history) {
        this.orderId = orderId;
        this.customerId = customerId;
        this.customerPhone = customerPhone;
        this.branchId = branchId;
        this.requiresIroning = requiresIroning;
        this.state = OrderStates.of(status);
        this.history.addAll(history);
    }

    /** Dựng lại hồ sơ đã lưu trong CSDL: trạng thái hiện tại và toàn bộ lịch sử (dùng bởi ProcessingRepository). */
    public static OrderProcessing restore(String orderId, String customerId, String customerPhone, String branchId,
                                          boolean requiresIroning, StatusCode status, List<StatusChange> history) {
        return new OrderProcessing(orderId, customerId, customerPhone, branchId, requiresIroning, status, history);
    }

    /** Chuyển sang trạng thái kế tiếp: trạng thái hiện tại tự quyết định trạng thái sau (State). */
    public synchronized StatusChange advance(String byEmployeeId) {
        StatusCode from = state.code();
        state = state.next(this);
        StatusChange change = new StatusChange(orderId, from, state.code(), byEmployeeId, LocalDateTime.now());
        history.add(change);
        return change;
    }

    public String orderId() { return orderId; }
    public String customerId() { return customerId; }
    public String customerPhone() { return customerPhone; }
    public String branchId() { return branchId; }
    public boolean requiresIroning() { return requiresIroning; }
    public StatusCode status() { return state.code(); }
    public List<StatusChange> history() { return Collections.unmodifiableList(history); }
}
