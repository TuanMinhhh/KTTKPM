package com.laundry.business.payment;

import java.util.List;

public interface PaymentRepository {
    Payment save(Payment p);
    List<Payment> findByOrderId(String orderId);
    List<Payment> findAll();
}
