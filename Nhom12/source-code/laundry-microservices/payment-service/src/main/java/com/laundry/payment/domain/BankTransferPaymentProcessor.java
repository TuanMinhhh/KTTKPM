package com.laundry.payment.domain;

/** Chuyển khoản: hỏi ngân hàng (qua BankGateway) xem đã nhận đủ tiền với nội dung của đơn chưa. */
public final class BankTransferPaymentProcessor implements PaymentProcessor {
    private final BankGateway bank;

    public BankTransferPaymentProcessor(BankGateway bank) {
        this.bank = bank;
    }

    @Override public PaymentMethod method() { return PaymentMethod.BANK_TRANSFER; }

    @Override
    public PaymentResult process(String orderId, long amount) {
        BankGateway.TransferCheck r = bank.checkTransfer(TransferInfo.contentFor(orderId), amount);
        return new PaymentResult(r.received(), r.transactionId(), r.message());
    }
}
