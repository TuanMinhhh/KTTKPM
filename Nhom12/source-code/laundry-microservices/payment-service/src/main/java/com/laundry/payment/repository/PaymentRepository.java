package com.laundry.payment.repository;

import com.laundry.payment.domain.Payment;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Repository;

/** Kho dữ liệu thanh toán (in-memory) của payment-service. */
@Repository
public class PaymentRepository {
    private final List<Payment> data = new ArrayList<>();

    public synchronized Payment save(Payment p) {
        data.add(p);
        return p;
    }

    public synchronized List<Payment> findByOrderId(String orderId) {
        return data.stream().filter(p -> p.orderId().equals(orderId)).toList();
    }

    public synchronized List<Payment> findAll() {
        return List.copyOf(new ArrayList<>(data));
    }
}
