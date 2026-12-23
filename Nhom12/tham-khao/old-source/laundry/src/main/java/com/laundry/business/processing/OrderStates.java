package com.laundry.business.processing;

import com.laundry.common.BusinessException;

/** Các trạng thái cụ thể của State. Đơn không có dịch vụ là/ủi sẽ bỏ qua trạng thái IRONING. */
public final class OrderStates {
    private OrderStates() {}

    public static OrderState initial() {
        return new Received();
    }

    public static final class Received implements OrderState {
        @Override public StatusCode code() { return StatusCode.RECEIVED; }
        @Override public OrderState next(OrderProcessing ctx) { return new Washing(); }
    }

    public static final class Washing implements OrderState {
        @Override public StatusCode code() { return StatusCode.WASHING; }
        @Override public OrderState next(OrderProcessing ctx) {
            return ctx.requiresIroning() ? new Ironing() : new Ready();
        }
    }

    public static final class Ironing implements OrderState {
        @Override public StatusCode code() { return StatusCode.IRONING; }
        @Override public OrderState next(OrderProcessing ctx) { return new Ready(); }
    }

    public static final class Ready implements OrderState {
        @Override public StatusCode code() { return StatusCode.READY; }
        @Override public OrderState next(OrderProcessing ctx) { return new Completed(); }
    }

    public static final class Completed implements OrderState {
        @Override public StatusCode code() { return StatusCode.COMPLETED; }
        @Override public OrderState next(OrderProcessing ctx) {
            throw new BusinessException("Đơn hàng đã hoàn tất, không thể chuyển trạng thái tiếp.");
        }
    }
}
