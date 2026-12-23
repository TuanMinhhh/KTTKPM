package com.laundry.data;

import com.laundry.business.payment.Payment;
import com.laundry.business.payment.PaymentRepository;
import java.util.List;

public class InMemoryPaymentRepository extends InMemoryStore<Payment> implements PaymentRepository {
    @Override public Payment save(Payment p) { return put(p.id(), p); }
    @Override public List<Payment> findByOrderId(String orderId) {
        return values().stream().filter(p -> p.orderId().equals(orderId)).toList();
    }
    @Override public List<Payment> findAll() { return values(); }
}
