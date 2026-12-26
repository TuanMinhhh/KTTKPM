package com.laundry.payment.domain;

/** Các Creator cụ thể của Factory Method. */
public final class PaymentCreators {
    private PaymentCreators() {}

    public static final class Cash extends PaymentCreator {
        @Override protected PaymentProcessor createProcessor() { return new CashPaymentProcessor(); }
    }

    public static final class BankTransfer extends PaymentCreator {
        private final BankGateway bank;
        public BankTransfer(BankGateway bank) { this.bank = bank; }
        @Override protected PaymentProcessor createProcessor() { return new BankTransferPaymentProcessor(bank); }
    }
}
