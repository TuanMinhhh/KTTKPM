package com.laundry.business.order;

import java.util.List;
import java.util.Optional;

public interface OrderRepository {
    Order save(Order o);
    Optional<Order> findById(String id);
    List<Order> findAll();
}
