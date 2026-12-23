package com.laundry.business.payment;

/** Các Creator cụ thể của Factory Method. */
public final class PaymentCreators {
    private PaymentCreators() {}

    public static final class Cash extends PaymentCreator {
        @Override protected PaymentProcessor createProcessor() { return new CashPaymentProcessor(); }
    }

    public static final class BankTransfer extends PaymentCreator {
        @Override protected PaymentProcessor createProcessor() { return new BankTransferPaymentProcessor(); }
    }

    public static final class Online extends PaymentCreator {
        private final PaymentGateway gateway;
        public Online(PaymentGateway gateway) { this.gateway = gateway; }
        @Override protected PaymentProcessor createProcessor() { return new OnlinePaymentProcessor(gateway); }
    }
}
