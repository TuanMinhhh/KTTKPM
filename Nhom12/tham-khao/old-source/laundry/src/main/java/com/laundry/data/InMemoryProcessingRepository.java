package com.laundry.data;

import com.laundry.business.processing.OrderProcessing;
import com.laundry.business.processing.ProcessingRepository;
import java.util.List;
import java.util.Optional;

public class InMemoryProcessingRepository extends InMemoryStore<OrderProcessing> implements ProcessingRepository {
    @Override public OrderProcessing save(OrderProcessing p) { return put(p.orderId(), p); }
    @Override public Optional<OrderProcessing> findByOrderId(String orderId) { return get(orderId); }
    @Override public List<OrderProcessing> findAll() { return values(); }
}
