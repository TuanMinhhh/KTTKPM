package com.laundry.business.processing;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Context của State: lưu trạng thái xử lý hiện tại và lịch sử thay đổi của một đơn hàng. */
public class OrderProcessing {
    private final String orderId;
    private final String customerId;
    private final boolean requiresIroning;
    private OrderState state = OrderStates.initial();
    private final List<StatusChange> history = new ArrayList<>();

    public OrderProcessing(String orderId, String customerId, boolean requiresIroning, String createdBy) {
        this.orderId = orderId;
        this.customerId = customerId;
        this.requiresIroning = requiresIroning;
        history.add(new StatusChange(orderId, null, state.code(), createdBy, LocalDateTime.now()));
    }

    public StatusChange advance(String byEmployeeId) {
        StatusCode from = state.code();
        state = state.next(this);
        StatusChange change = new StatusChange(orderId, from, state.code(), byEmployeeId, LocalDateTime.now());
        history.add(change);
        return change;
    }

    public String orderId() { return orderId; }
    public String customerId() { return customerId; }
    public boolean requiresIroning() { return requiresIroning; }
    public StatusCode status() { return state.code(); }
    public List<StatusChange> history() { return Collections.unmodifiableList(history); }
}
