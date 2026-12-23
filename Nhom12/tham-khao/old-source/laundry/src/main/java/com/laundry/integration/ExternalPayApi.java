package com.laundry.integration;

/**
 * Mô phỏng API cổng thanh toán bên ngoài (Adaptee của mẫu Adapter).
 * Giao diện của nó khác với PaymentGateway mà hệ thống mong muốn.
 */
public class ExternalPayApi {
    public record ChargeResult(String code, String txnId, String message) {}

    private boolean failNext;
    private int counter;

    /** Dùng khi kiểm thử: lần gọi kế tiếp sẽ bị từ chối. */
    public void setFailNext(boolean failNext) { this.failNext = failNext; }

    public ChargeResult makeCharge(String merchantRef, long amountVnd) {
        if (failNext) {
            failNext = false;
            return new ChargeResult("51", null, "Số dư không đủ");
        }
        counter++;
        return new ChargeResult("00", String.format("TXN%06d", counter), "Giao dịch thành công");
    }
}
