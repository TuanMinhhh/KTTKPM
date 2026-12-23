package com.laundry.business.processing;

import java.util.List;
import java.util.Optional;

public interface ProcessingRepository {
    OrderProcessing save(OrderProcessing p);
    Optional<OrderProcessing> findByOrderId(String orderId);
    List<OrderProcessing> findAll();
}
