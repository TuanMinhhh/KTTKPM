package com.laundry.payment.integration;

import com.laundry.payment.domain.PaymentGateway;
import org.springframework.stereotype.Component;

/** Mẫu Adapter: đưa ExternalPayApi về giao diện PaymentGateway của hệ thống. */
@Component
public class PaymentGatewayAdapter implements PaymentGateway {
    private final ExternalPayApi api;

    public PaymentGatewayAdapter(ExternalPayApi api) {
        this.api = api;
    }

    @Override
    public GatewayResponse charge(String orderId, long amount) {
        ExternalPayApi.ChargeResult r = api.makeCharge(orderId, amount);
        return new GatewayResponse("00".equals(r.code()), r.txnId(), r.message());
    }
}
