package com.laundry.processing.domain;

import com.laundry.common.security.Role;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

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
    private final boolean homeDelivery;
    private OrderState state = OrderStates.initial();
    private final List<StatusChange> history = new ArrayList<>();

    public OrderProcessing(String orderId, String customerId, String customerPhone, String branchId,
                           boolean requiresIroning, boolean homeDelivery, String createdBy) {
        this.orderId = orderId;
        this.customerId = customerId;
        this.customerPhone = customerPhone;
        this.branchId = branchId;
        this.requiresIroning = requiresIroning;
        this.homeDelivery = homeDelivery;
        history.add(new StatusChange(orderId, null, state.code(), createdBy, LocalDateTime.now()));
    }

    private OrderProcessing(String orderId, String customerId, String customerPhone, String branchId,
                            boolean requiresIroning, boolean homeDelivery, StatusCode status, List<StatusChange> history) {
        this.orderId = orderId;
        this.customerId = customerId;
        this.customerPhone = customerPhone;
        this.branchId = branchId;
        this.requiresIroning = requiresIroning;
        this.homeDelivery = homeDelivery;
        this.state = OrderStates.of(status);
        this.history.addAll(history);
    }

    /** Dựng lại hồ sơ đã lưu trong CSDL: trạng thái hiện tại và toàn bộ lịch sử (dùng bởi ProcessingRepository). */
    public static OrderProcessing restore(String orderId, String customerId, String customerPhone, String branchId,
                                          boolean requiresIroning, boolean homeDelivery, StatusCode status,
                                          List<StatusChange> history) {
        return new OrderProcessing(orderId, customerId, customerPhone, branchId, requiresIroning, homeDelivery, status, history);
    }

    /** Chuyển sang trạng thái kế tiếp: trạng thái hiện tại tự quyết định trạng thái sau (State). */
    public synchronized StatusChange advance(String byEmployeeId) {
        StatusCode from = state.code();
        state = state.next(this);
        StatusChange change = new StatusChange(orderId, from, state.code(), byEmployeeId, LocalDateTime.now());
        history.add(change);
        return change;
    }

    /** Trạng thái kế tiếp (rỗng nếu đơn đã hoàn tất). */
    public Optional<StatusCode> nextStatus() {
        return state.performer(this) == null ? Optional.empty() : Optional.of(state.next(this).code());
    }

    /** Vai trò được chuyển đơn sang trạng thái kế tiếp (null nếu đơn đã hoàn tất). */
    public Role nextPerformer() {
        return state.performer(this);
    }

    /** Toàn bộ các bước đơn này sẽ đi qua, từ đầu đến cuối (để hiển thị tiến trình). */
    public List<StatusCode> plannedSteps() {
        List<StatusCode> steps = new ArrayList<>();
        OrderState s = OrderStates.initial();
        steps.add(s.code());
        while (s.performer(this) != null) {
            s = s.next(this);
            steps.add(s.code());
        }
        return steps;
    }

    public String orderId() { return orderId; }
    public String customerId() { return customerId; }
    public String customerPhone() { return customerPhone; }
    public String branchId() { return branchId; }
    public boolean requiresIroning() { return requiresIroning; }
    public boolean homeDelivery() { return homeDelivery; }
    public StatusCode status() { return state.code(); }
    public List<StatusChange> history() { return Collections.unmodifiableList(history); }
}
