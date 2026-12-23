package com.laundry.data;

import com.laundry.business.delivery.Delivery;
import com.laundry.business.delivery.DeliveryRepository;
import java.util.List;
import java.util.Optional;

public class InMemoryDeliveryRepository extends InMemoryStore<Delivery> implements DeliveryRepository {
    @Override public Delivery save(Delivery d) { return put(d.orderId(), d); }
    @Override public Optional<Delivery> findByOrderId(String orderId) { return get(orderId); }
    @Override public List<Delivery> findAll() { return values(); }
}
