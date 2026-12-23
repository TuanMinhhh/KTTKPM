package com.laundry.business.payment;

public final class OnlinePaymentProcessor implements PaymentProcessor {
    private final PaymentGateway gateway;

    public OnlinePaymentProcessor(PaymentGateway gateway) {
        this.gateway = gateway;
    }

    @Override public PaymentMethod method() { return PaymentMethod.ONLINE; }

    @Override
    public PaymentResult process(String orderId, long amount) {
        PaymentGateway.GatewayResponse r = gateway.charge(orderId, amount);
        return new PaymentResult(r.approved(), r.transactionId(), r.message());
    }
}
