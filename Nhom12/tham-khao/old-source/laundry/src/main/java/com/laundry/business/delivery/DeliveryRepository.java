package com.laundry.business.delivery;

import java.util.List;
import java.util.Optional;

public interface DeliveryRepository {
    Delivery save(Delivery d);
    Optional<Delivery> findByOrderId(String orderId);
    List<Delivery> findAll();
}
