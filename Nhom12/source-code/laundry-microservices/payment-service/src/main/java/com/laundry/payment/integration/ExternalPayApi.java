package com.laundry.payment.integration;

import org.springframework.stereotype.Component;

/**
 * Mô phỏng API cổng thanh toán bên ngoài (Adaptee của mẫu Adapter).
 * Giao diện của nó (makeCharge, mã "00"/"51") khác với PaymentGateway mà hệ thống mong muốn.
 */
@Component
public class ExternalPayApi {
    public record ChargeResult(String code, String txnId, String message) {}

    private boolean failNext;
    private int counter;

    /** Dùng khi kiểm thử/demo: lần gọi kế tiếp sẽ bị từ chối. */
    public synchronized void setFailNext(boolean failNext) {
        this.failNext = failNext;
    }

    public synchronized ChargeResult makeCharge(String merchantRef, long amountVnd) {
        if (failNext) {
            failNext = false;
            return new ChargeResult("51", null, "Số dư không đủ");
        }
        counter++;
        return new ChargeResult("00", String.format("TXN%06d", counter), "Giao dịch thành công");
    }
}
