package com.laundry.processing.domain;

import com.laundry.common.BusinessException;
import com.laundry.common.security.Role;

/**
 * Các trạng thái cụ thể của State. Khách luôn mang đồ đến cửa hàng; luồng xử lý:
 * <pre>
 *   Đã tiếp nhận → Đang giặt → [Đang ủi/hoàn thiện] → Sẵn sàng giao → [Đang giao] → Hoàn tất
 *                 └──────────── NV xử lý ────────────┘                └─ NV giao nhận ─┘
 * </pre>
 *  - Đơn không có dịch vụ là/ủi bỏ qua "Đang ủi/hoàn thiện".
 *  - Đơn giao tận nhà: NV giao nhận chuyển "Sẵn sàng giao → Đang giao → Hoàn tất".
 *  - Khách tự đến lấy: NV tiếp nhận giao đồ tại quầy và chuyển "Sẵn sàng giao → Hoàn tất".
 */
public final class OrderStates {
    private OrderStates() {}

    public static OrderState initial() {
        return new Received();
    }

    /** Đối tượng trạng thái ứng với mã đã lưu trong CSDL (dùng khi đọc hồ sơ xử lý ra). */
    public static OrderState of(StatusCode code) {
        return switch (code) {
            case RECEIVED -> new Received();
            case WASHING -> new Washing();
            case IRONING -> new Ironing();
            case READY -> new Ready();
            case DELIVERING -> new Delivering();
            case COMPLETED -> new Completed();
        };
    }

    public static final class Received implements OrderState {
        @Override public StatusCode code() { return StatusCode.RECEIVED; }
        @Override public OrderState next(OrderProcessing ctx) { return new Washing(); }
        @Override public Role performer(OrderProcessing ctx) { return Role.PROCESSOR; }
    }

    public static final class Washing implements OrderState {
        @Override public StatusCode code() { return StatusCode.WASHING; }
        @Override public OrderState next(OrderProcessing ctx) {
            return ctx.requiresIroning() ? new Ironing() : new Ready();
        }
        @Override public Role performer(OrderProcessing ctx) { return Role.PROCESSOR; }
    }

    public static final class Ironing implements OrderState {
        @Override public StatusCode code() { return StatusCode.IRONING; }
        @Override public OrderState next(OrderProcessing ctx) { return new Ready(); }
        @Override public Role performer(OrderProcessing ctx) { return Role.PROCESSOR; }
    }

    public static final class Ready implements OrderState {
        @Override public StatusCode code() { return StatusCode.READY; }
        @Override public OrderState next(OrderProcessing ctx) {
            return ctx.homeDelivery() ? new Delivering() : new Completed();
        }
        @Override public Role performer(OrderProcessing ctx) {
            return ctx.homeDelivery() ? Role.COURIER : Role.RECEPTION;
        }
    }

    public static final class Delivering implements OrderState {
        @Override public StatusCode code() { return StatusCode.DELIVERING; }
        @Override public OrderState next(OrderProcessing ctx) { return new Completed(); }
        @Override public Role performer(OrderProcessing ctx) { return Role.COURIER; }
    }

    public static final class Completed implements OrderState {
        @Override public StatusCode code() { return StatusCode.COMPLETED; }
        @Override public OrderState next(OrderProcessing ctx) {
            throw new BusinessException("Đơn hàng đã hoàn tất, không thể chuyển trạng thái tiếp.");
        }
        @Override public Role performer(OrderProcessing ctx) { return null; }
    }
}
