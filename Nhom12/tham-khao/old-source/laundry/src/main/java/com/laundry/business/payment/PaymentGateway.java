package com.laundry.business.payment;

/** Giao diện cổng thanh toán mà hệ thống mong muốn. Adapter ở tầng tích hợp chuyển từ API bên ngoài về giao diện này. */
public interface PaymentGateway {
    GatewayResponse charge(String orderId, long amount);

    record GatewayResponse(boolean approved, String transactionId, String message) {}
}
