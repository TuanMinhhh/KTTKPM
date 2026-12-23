package com.laundry.business.payment;

public final class CashPaymentProcessor implements PaymentProcessor {
    @Override public PaymentMethod method() { return PaymentMethod.CASH; }
    @Override public PaymentResult process(String orderId, long amount) {
        return new PaymentResult(true, "TM-" + orderId, "Đã thu tiền mặt tại quầy");
    }
}
