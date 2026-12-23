package com.laundry.business.payment;

public final class BankTransferPaymentProcessor implements PaymentProcessor {
    @Override public PaymentMethod method() { return PaymentMethod.BANK_TRANSFER; }
    @Override public PaymentResult process(String orderId, long amount) {
        return new PaymentResult(true, "CK-" + orderId, "Đã xác nhận chuyển khoản");
    }
}
